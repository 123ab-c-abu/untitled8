package com.campus.forum.controller;

import com.campus.forum.common.Result;
import com.campus.forum.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record RegisterRequest(
            @NotBlank(message = "用户名不能为空") @Size(min = 3, max = 20, message = "用户名3-20位") String username,
            @NotBlank(message = "密码不能为空") @Size(min = 6, max = 30, message = "密码6-30位") String password,
            @NotBlank(message = "昵称不能为空") @Size(max = 20, message = "昵称最多20字") String nickname) {
    }

    public record LoginRequest(@NotBlank(message = "用户名不能为空") String username,
                               @NotBlank(message = "密码不能为空") String password) {
    }

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        userService.register(request.username(), request.password(), request.nickname());
        return Result.success();
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(userService.login(request.username(), request.password()));
    }
}