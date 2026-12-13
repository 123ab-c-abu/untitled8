package com.campus.forum.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.BusinessException;
import com.campus.forum.entity.Post;
import com.campus.forum.mapper.PostMapper;
import com.campus.forum.vo.PostVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PostService {

    private final PostMapper postMapper;
    private final AiService aiService;

    public PostService(PostMapper postMapper, AiService aiService) {
        this.postMapper = postMapper;
        this.aiService = aiService;
    }

    @Transactional
    public Post createPost(Long boardId, Long authorId, String title, String content) {
        AiService.AuditResult audit = aiService.auditPost(title, content);
        Post post = new Post();
        post.setBoardId(boardId);
        post.setAuthorId(authorId);
        post.setTitle(title);
        post.setContent(content);
        post.setStatus(audit.passed() ? 1 : 2);
        post.setAuditReason(audit.reason());
        post.setIsTop(0);
        post.setIsEssence(0);
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        postMapper.insert(post);
        return post;
    }

    public IPage<PostVO> listPosts(Long boardId, String keyword, String sort, int page, int size) {
        return postMapper.selectPostPage(new Page<>(page, size), boardId, keyword, sort);
    }

    public PostVO getDetail(Long postId, Long currentUserId, String role) {
        PostVO post = postMapper.selectPostVOById(postId);
        if (post == null || post.getStatus() == 3) {
            throw new BusinessException(404, "帖子不存在");
        }
        boolean isAuthor = post.getAuthorId().equals(currentUserId);
        boolean isAdmin = "ADMIN".equals(role);
        if (post.getStatus() != 1 && !isAuthor && !isAdmin) {
            throw new BusinessException(403, "帖子不可见");
        }
        postMapper.increaseViewCount(postId);
        return post;
    }

    public List<Post> listMine(Long userId) {
        return postMapper.selectMine(userId);
    }

    public List<Post> listByAuthor(Long authorId) {
        return postMapper.selectPublicByAuthor(authorId);
    }

    @Transactional
    public void updatePost(Long postId, Long userId, String role, String title, String content) {
        Post post = requireOwnership(postId, userId, role);
        post.setTitle(title);
        post.setContent(content);
        postMapper.updateById(post);
    }

    @Transactional
    public void deletePost(Long postId, Long userId, String role) {
        Post post = requireOwnership(postId, userId, role);
        post.setStatus(3);
        postMapper.updateById(post);
    }

    private Post requireOwnership(Long postId, Long userId, String role) {
        Post post = postMapper.selectById(postId);
        if (post == null || post.getStatus() == 3) {
            throw new BusinessException(404, "帖子不存在");
        }
        if (!post.getAuthorId().equals(userId) && !"ADMIN".equals(role)) {
            throw new BusinessException(403, "无权操作");
        }
        return post;
    }
}