package com.campus.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.forum.entity.Comment;
import com.campus.forum.vo.CommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Update("UPDATE forum_comment SET like_count = like_count + #{delta} WHERE id = #{id}")
    int updateLikeCount(@Param("id") Long id, @Param("delta") int delta);

    @Select("SELECT c.*, u.nickname AS author_nickname, r.nickname AS reply_to_nickname "
            + "FROM forum_comment c "
            + "LEFT JOIN sys_user u ON c.author_id = u.id "
            + "LEFT JOIN sys_user r ON c.reply_to_user_id = r.id "
            + "WHERE c.post_id = #{postId} AND c.status = 1 "
            + "ORDER BY c.created_at ASC")
    List<CommentVO> selectByPost(@Param("postId") Long postId);
}