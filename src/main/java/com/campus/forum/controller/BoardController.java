package com.campus.forum.controller;

import com.campus.forum.common.Result;
import com.campus.forum.mapper.BoardMapper;
import com.campus.forum.vo.BoardVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/boards")
public class BoardController {

    private final BoardMapper boardMapper;

    public BoardController(BoardMapper boardMapper) {
        this.boardMapper = boardMapper;
    }

    @GetMapping
    public Result<List<BoardVO>> list() {
        return Result.success(boardMapper.selectBoardsWithCount());
    }
}