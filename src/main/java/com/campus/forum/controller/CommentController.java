package com.campus.forum.controller;

import com.campus.forum.common.Result;
import com.campus.forum.service.CommentService;
import com.campus.forum.vo.CommentVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    public record CreateCommentRequest(@NotNull Long postId,
                                       Long parentId,
                                       @NotBlank(message = "评论内容不能为空") @Size(max = 1000) String content) {
    }

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/post/{postId}")
    public Result<List<CommentVO>> listByPost(@PathVariable Long postId) {
        return Result.success(commentService.listByPost(postId));
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody CreateCommentRequest request,
                            @RequestAttribute Long userId) {
        commentService.addComment(request.postId(), userId, request.parentId(), request.content());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id,
                               @RequestAttribute Long userId,
                               @RequestAttribute String role) {
        commentService.deleteComment(id, userId, role);
        return Result.success();
    }
}