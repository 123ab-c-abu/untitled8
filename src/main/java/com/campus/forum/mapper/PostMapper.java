package com.campus.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.entity.Post;
import com.campus.forum.vo.PostVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface PostMapper extends BaseMapper<Post> {

    @Update("UPDATE forum_post SET view_count = view_count + 1 WHERE id = #{id}")
    int increaseViewCount(@Param("id") Long id);

    @Update("UPDATE forum_post SET like_count = like_count + #{delta} WHERE id = #{id}")
    int updateLikeCount(@Param("id") Long id, @Param("delta") int delta);

    @Update("UPDATE forum_post SET comment_count = comment_count + #{delta} WHERE id = #{id}")
    int updateCommentCount(@Param("id") Long id, @Param("delta") int delta);

    /** 首页分页：关联作者昵称与版块名，置顶优先 */
    @Select("<script>"
            + "SELECT p.*, u.nickname AS author_nickname, u.avatar_url AS author_avatar, b.name AS board_name "
            + "FROM forum_post p "
            + "LEFT JOIN sys_user u ON p.author_id = u.id "
            + "LEFT JOIN forum_board b ON p.board_id = b.id "
            + "WHERE p.status = 1 "
            + "<if test='boardId != null'> AND p.board_id = #{boardId} </if>"
            + "<if test='keyword != null and keyword != \"\"'>"
            + " AND (p.title LIKE CONCAT('%', #{keyword}, '%') OR p.content LIKE CONCAT('%', #{keyword}, '%'))"
            + "</if>"
            + "ORDER BY p.is_top DESC, "
            + "<choose>"
            + "<when test='sort == \"hot\"'>p.like_count DESC, p.comment_count DESC</when>"
            + "<otherwise>p.created_at DESC</otherwise>"
            + "</choose>"
            + "</script>")
    IPage<PostVO> selectPostPage(Page<PostVO> page,
                                 @Param("boardId") Long boardId,
                                 @Param("keyword") String keyword,
                                 @Param("sort") String sort);

    @Select("SELECT p.*, u.nickname AS author_nickname, u.avatar_url AS author_avatar, b.name AS board_name "
            + "FROM forum_post p "
            + "LEFT JOIN sys_user u ON p.author_id = u.id "
            + "LEFT JOIN forum_board b ON p.board_id = b.id "
            + "WHERE p.id = #{id}")
    PostVO selectPostVOById(@Param("id") Long id);

    /** 我的帖子：包含审核拒绝记录，仅自己可见 */
    @Select("SELECT * FROM forum_post WHERE author_id = #{authorId} AND status <> 3 ORDER BY created_at DESC")
    java.util.List<Post> selectMine(@Param("authorId") Long authorId);

    /** 他人主页：只展示正常帖子 */
    @Select("SELECT * FROM forum_post WHERE author_id = #{authorId} AND status = 1 ORDER BY created_at DESC")
    java.util.List<Post> selectPublicByAuthor(@Param("authorId") Long authorId);

    /** 管理后台帖子列表：可按状态筛选 */
    @Select("<script>"
            + "SELECT p.*, u.nickname AS author_nickname, b.name AS board_name "
            + "FROM forum_post p "
            + "LEFT JOIN sys_user u ON p.author_id = u.id "
            + "LEFT JOIN forum_board b ON p.board_id = b.id "
            + "WHERE p.status &lt;&gt; 3 "
            + "<if test='status != null'> AND p.status = #{status} </if>"
            + "ORDER BY p.created_at DESC"
            + "</script>")
    IPage<PostVO> selectAdminPostPage(Page<PostVO> page, @Param("status") Integer status);
}