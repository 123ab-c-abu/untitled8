package com.campus.forum.service;

import com.campus.forum.common.BusinessException;
import com.campus.forum.entity.Comment;
import com.campus.forum.entity.Post;
import com.campus.forum.mapper.CommentMapper;
import com.campus.forum.mapper.PostMapper;
import com.campus.forum.vo.CommentVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final NotificationService notificationService;

    public CommentService(CommentMapper commentMapper, PostMapper postMapper,
                          NotificationService notificationService) {
        this.commentMapper = commentMapper;
        this.postMapper = postMapper;
        this.notificationService = notificationService;
    }

    @Transactional
    public void addComment(Long postId, Long authorId, Long parentId, String content) {
        Post post = postMapper.selectById(postId);
        if (post == null || post.getStatus() != 1) {
            throw new BusinessException("帖子不存在或不可评论");
        }

        Long replyToUserId = null;
        if (parentId != null) {
            Comment parent = commentMapper.selectById(parentId);
            if (parent == null || parent.getStatus() != 1 || !parent.getPostId().equals(postId)) {
                throw new BusinessException("回复的评论不存在");
            }
            replyToUserId = parent.getAuthorId();
        }

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setAuthorId(authorId);
        comment.setParentId(parentId);
        comment.setReplyToUserId(replyToUserId);
        comment.setContent(content);
        comment.setStatus(1);
        comment.setLikeCount(0);
        commentMapper.insert(comment);
        postMapper.updateCommentCount(postId, 1);

        if (replyToUserId != null) {
            notificationService.send(replyToUserId, authorId, "REPLY", postId, comment.getId(), "回复了你的评论");
        } else {
            notificationService.send(post.getAuthorId(), authorId, "COMMENT", postId, comment.getId(), "评论了你的帖子");
        }
    }

    public List<CommentVO> listByPost(Long postId) {
        return commentMapper.selectByPost(postId);
    }

    @Transactional
    public void deleteComment(Long commentId, Long userId, String role) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getStatus() == 3) {
            throw new BusinessException(404, "评论不存在");
        }
        if (!comment.getAuthorId().equals(userId) && !"ADMIN".equals(role)) {
            throw new BusinessException(403, "无权操作");
        }
        comment.setStatus(3);
        commentMapper.updateById(comment);
        postMapper.updateCommentCount(comment.getPostId(), -1);
    }
}