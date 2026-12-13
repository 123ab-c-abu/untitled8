package com.campus.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.forum.entity.Board;
import com.campus.forum.vo.BoardVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BoardMapper extends BaseMapper<Board> {

    /** 版块列表附带正常帖子数，供首页侧栏展示 */
    @Select("SELECT b.*, "
            + "(SELECT COUNT(*) FROM forum_post p WHERE p.board_id = b.id AND p.status = 1) AS post_count "
            + "FROM forum_board b ORDER BY b.sort_order ASC, b.id ASC")
    List<BoardVO> selectBoardsWithCount();
}