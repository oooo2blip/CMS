package com.cms.blog.controller;

import com.cms.blog.common.Result;
import com.cms.blog.dto.LoginDTO;
import com.cms.blog.dto.RegisterDTO;
import com.cms.blog.dto.UpdatePasswordDTO;
import com.cms.blog.dto.UpdateProfileDTO;
import com.cms.blog.security.UserPrincipal;
import com.cms.blog.service.UserService;
import com.cms.blog.vo.LoginVO;
import com.cms.blog.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = userService.login(loginDTO);
        return Result.success("登录成功", loginVO);
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO registerDTO) {
        UserVO userVO = userService.register(registerDTO);
        return Result.success("注册成功", userVO);
    }

    @GetMapping("/me")
    public Result<UserVO> getCurrentUser(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null) {
            return Result.error(401, "未登录");
        }
        UserVO userVO = userService.getCurrentUser(principal.getId());
        return Result.success(userVO);
    }

    @PutMapping("/profile")
    public Result<UserVO> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateProfileDTO dto) {
        if (principal == null) {
            return Result.error(401, "未登录");
        }
        UserVO userVO = userService.updateProfile(principal.getId(), dto);
        return Result.success("更新成功", userVO);
    }

    @PutMapping("/password")
    public Result<Boolean> updatePassword(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdatePasswordDTO dto) {
        if (principal == null) {
            return Result.error(401, "未登录");
        }
        boolean success = userService.updatePassword(principal.getId(), dto);
        return Result.success("密码更新成功", success);
    }

    @GetMapping("/check-username")
    public Result<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.checkUsernameExists(username);
        return Result.success(exists);
    }
}
