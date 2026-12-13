package com.campus.forum.controller;

import com.campus.forum.common.Result;
import com.campus.forum.entity.Post;
import com.campus.forum.service.PostService;
import com.campus.forum.service.UserService;
import com.campus.forum.vo.UserVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    public record UpdateProfileRequest(@NotBlank @Size(max = 20) String nickname,
                                       @Size(max = 255) String avatarUrl,
                                       @Size(max = 200) String bio) {
    }

    public record ChangePasswordRequest(@NotBlank String oldPassword,
                                        @NotBlank @Size(min = 6, max = 30) String newPassword) {
    }

    private final UserService userService;
    private final PostService postService;

    public UserController(UserService userService, PostService postService) {
        this.userService = userService;
        this.postService = postService;
    }

    @GetMapping("/me")
    public Result<UserVO> me(@RequestAttribute Long userId) {
        return Result.success(userService.getVO(userId));
    }

    @PutMapping("/me")
    public Result<Void> updateProfile(@RequestAttribute Long userId,
                                      @Valid @RequestBody UpdateProfileRequest request) {
        userService.updateProfile(userId, request.nickname(), request.avatarUrl(), request.bio());
        return Result.success();
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@RequestAttribute Long userId,
                                       @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(userId, request.oldPassword(), request.newPassword());
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<UserVO> detail(@PathVariable Long id) {
        return Result.success(userService.getVO(id));
    }

    @GetMapping("/{id}/posts")
    public Result<List<Post>> posts(@PathVariable Long id) {
        return Result.success(postService.listByAuthor(id));
    }
}