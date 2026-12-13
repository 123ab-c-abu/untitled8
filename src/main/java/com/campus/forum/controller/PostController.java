package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.forum.common.Result;
import com.campus.forum.entity.Post;
import com.campus.forum.service.PostService;
import com.campus.forum.vo.PostVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    public record CreatePostRequest(@NotNull(message = "请选择版块") Long boardId,
                                    @NotBlank(message = "标题不能为空") @Size(max = 200) String title,
                                    @NotBlank(message = "内容不能为空") @Size(max = 10000) String content) {
    }

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public Result<IPage<PostVO>> list(@RequestParam(required = false) Long boardId,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(defaultValue = "new") String sort,
                                      @RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size) {
        return Result.success(postService.listPosts(boardId, keyword, sort, page, size));
    }

    @GetMapping("/{id}")
    public Result<PostVO> detail(@PathVariable Long id,
                                 @RequestAttribute(required = false) Long userId,
                                 @RequestAttribute(required = false) String role) {
        return Result.success(postService.getDetail(id, userId, role));
    }

    @GetMapping("/mine")
    public Result<List<Post>> mine(@RequestAttribute Long userId) {
        return Result.success(postService.listMine(userId));
    }

    @PostMapping
    public Result<Post> create(@Valid @RequestBody CreatePostRequest request,
                               @RequestAttribute Long userId) {
        return Result.success(postService.createPost(
                request.boardId(), userId, request.title(), request.content()));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,
                               @Valid @RequestBody CreatePostRequest request,
                               @RequestAttribute Long userId,
                               @RequestAttribute String role) {
        postService.updatePost(id, userId, role, request.title(), request.content());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id,
                               @RequestAttribute Long userId,
                               @RequestAttribute String role) {
        postService.deletePost(id, userId, role);
        return Result.success();
    }
}