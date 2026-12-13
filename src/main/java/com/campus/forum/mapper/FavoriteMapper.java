package com.campus.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.forum.entity.Favorite;
import com.campus.forum.vo.PostVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {

    @Select("SELECT p.*, u.nickname AS author_nickname, u.avatar_url AS author_avatar, b.name AS board_name "
            + "FROM forum_favorite f "
            + "JOIN forum_post p ON f.post_id = p.id "
            + "LEFT JOIN sys_user u ON p.author_id = u.id "
            + "LEFT JOIN forum_board b ON p.board_id = b.id "
            + "WHERE f.user_id = #{userId} AND p.status <> 3 "
            + "ORDER BY f.created_at DESC")
    List<PostVO> selectFavoritePosts(@Param("userId") Long userId);
}