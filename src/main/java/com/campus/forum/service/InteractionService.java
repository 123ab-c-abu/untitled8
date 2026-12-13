package com.campus.forum.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.forum.entity.Favorite;
import com.campus.forum.entity.Like;
import com.campus.forum.entity.Post;
import com.campus.forum.mapper.CommentMapper;
import com.campus.forum.mapper.FavoriteMapper;
import com.campus.forum.mapper.LikeMapper;
import com.campus.forum.mapper.PostMapper;
import com.campus.forum.vo.PostVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class InteractionService {

    private final LikeMapper likeMapper;
    private final FavoriteMapper favoriteMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final NotificationService notificationService;

    public InteractionService(LikeMapper likeMapper, FavoriteMapper favoriteMapper,
                              PostMapper postMapper, CommentMapper commentMapper,
                              NotificationService notificationService) {
        this.likeMapper = likeMapper;
        this.favoriteMapper = favoriteMapper;
        this.postMapper = postMapper;
        this.commentMapper = commentMapper;
        this.notificationService = notificationService;
    }

    /** 点赞/取消点赞，返回当前是否已赞 */
    @Transactional
    public boolean toggleLike(Long userId, String targetType, Long targetId) {
        Like existing = likeMapper.selectOne(new LambdaQueryWrapper<Like>()
                .eq(Like::getUserId, userId)
                .eq(Like::getTargetType, targetType)
                .eq(Like::getTargetId, targetId));
        if (existing != null) {
            likeMapper.deleteById(existing.getId());
            updateLikeCount(targetType, targetId, -1);
            return false;
        }
        Like like = new Like();
        like.setUserId(userId);
        like.setTargetType(targetType);
        like.setTargetId(targetId);
        likeMapper.insert(like);
        updateLikeCount(targetType, targetId, 1);

        if ("POST".equals(targetType)) {
            Post post = postMapper.selectById(targetId);
            if (post != null) {
                notificationService.send(post.getAuthorId(), userId, "LIKE", post.getId(), null, "点赞了你的帖子");
            }
        }
        return true;
    }

    private void updateLikeCount(String targetType, Long targetId, int delta) {
        if ("POST".equals(targetType)) {
            postMapper.updateLikeCount(targetId, delta);
        } else {
            commentMapper.updateLikeCount(targetId, delta);
        }
    }

    @Transactional
    public boolean toggleFavorite(Long userId, Long postId) {
        Favorite existing = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getPostId, postId));
        if (existing != null) {
            favoriteMapper.deleteById(existing.getId());
            return false;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setPostId(postId);
        favoriteMapper.insert(favorite);
        return true;
    }

    public Map<String, Boolean> state(Long userId, Long postId) {
        boolean liked = likeMapper.selectCount(new LambdaQueryWrapper<Like>()
                .eq(Like::getUserId, userId)
                .eq(Like::getTargetType, "POST")
                .eq(Like::getTargetId, postId)) > 0;
        boolean favorited = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getPostId, postId)) > 0;
        Map<String, Boolean> result = new LinkedHashMap<>();
        result.put("liked", liked);
        result.put("favorited", favorited);
        return result;
    }

    public List<PostVO> myFavorites(Long userId) {
        return favoriteMapper.selectFavoritePosts(userId);
    }
}