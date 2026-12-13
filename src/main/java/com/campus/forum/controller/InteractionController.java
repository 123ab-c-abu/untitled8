package com.campus.forum.controller;

import com.campus.forum.common.Result;
import com.campus.forum.service.InteractionService;
import com.campus.forum.vo.PostVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class InteractionController {

    public record LikeRequest(@NotBlank String targetType, @NotNull Long targetId) {
    }

    public record FavoriteRequest(@NotNull Long postId) {
    }

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    @PostMapping("/likes/toggle")
    public Result<Boolean> toggleLike(@Valid @RequestBody LikeRequest request,
                                      @RequestAttribute Long userId) {
        return Result.success(interactionService.toggleLike(
                userId, request.targetType(), request.targetId()));
    }

    @PostMapping("/favorites/toggle")
    public Result<Boolean> toggleFavorite(@Valid @RequestBody FavoriteRequest request,
                                          @RequestAttribute Long userId) {
        return Result.success(interactionService.toggleFavorite(userId, request.postId()));
    }

    @GetMapping("/favorites/my")
    public Result<List<PostVO>> myFavorites(@RequestAttribute Long userId) {
        return Result.success(interactionService.myFavorites(userId));
    }

    @GetMapping("/interactions/state")
    public Result<Map<String, Boolean>> state(@RequestParam Long postId,
                                              @RequestAttribute Long userId) {
        return Result.success(interactionService.state(userId, postId));
    }
}