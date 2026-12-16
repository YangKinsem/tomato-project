package com.clock.tomato.controller;

import com.clock.tomato.pojo.dto.UserLoginDTO;
import com.clock.tomato.pojo.dto.UserRegisterDTO;
import com.clock.tomato.pojo.dto.UserSettingsUpdateDTO;
import com.clock.tomato.pojo.dto.UserUpdateDTO;
import com.clock.tomato.pojo.vo.UserResponseVO;
import com.clock.tomato.pojo.vo.UserSettingsVO;
import com.clock.tomato.service.UserService;
import com.clock.tomato.util.ApiResponse;
import com.clock.tomato.util.AuthUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/users")
@Tag(name = "用户管理", description = "用户注册、登录、信息管理相关接口")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "创建新用户账号")
    public ApiResponse<UserResponseVO> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        try {
            UserResponseVO response = userService.register(registerDTO);
            return ApiResponse.success(response);
        } catch (Exception e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }
    
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录并获取JWT认证令牌")
    public ApiResponse<UserResponseVO> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        try {
            UserResponseVO response = userService.login(loginDTO);
            return ApiResponse.success(response);
        } catch (Exception e) {
            return ApiResponse.error(401, e.getMessage());
        }
    }
    
    @GetMapping("/profile")
    @Operation(summary = "获取用户信息", description = "获取当前登录用户的个人资料")
    public ApiResponse<UserResponseVO> getUserProfile() {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ApiResponse.error(401, "未登录或认证已过期");
            }
            UserResponseVO response = userService.getUserProfile(userId);
            return ApiResponse.success(response);
        } catch (Exception e) {
            return ApiResponse.error(500, e.getMessage());
        }
    }
    
    @PutMapping("/profile")
    @Operation(summary = "更新用户信息", description = "更新当前登录用户的个人资料")
    public ApiResponse<UserResponseVO> updateUserProfile(@Valid @RequestBody UserUpdateDTO updateDTO) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ApiResponse.error(401, "未登录或认证已过期");
            }
            UserResponseVO response = userService.updateUserProfile(userId, updateDTO);
            return ApiResponse.success(response);
        } catch (Exception e) {
            return ApiResponse.error(500, e.getMessage());
        }
    }
    
    @GetMapping("/settings")
    @Operation(summary = "获取用户设置", description = "获取当前登录用户的应用设置")
    public ApiResponse<UserSettingsVO> getUserSettings() {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ApiResponse.error(401, "未登录或认证已过期");
            }
            UserSettingsVO response = userService.getUserSettings(userId);
            return ApiResponse.success(response);
        } catch (Exception e) {
            return ApiResponse.error(500, e.getMessage());
        }
    }
    
    @PutMapping("/settings")
    @Operation(summary = "更新用户设置", description = "更新当前登录用户的应用设置")
    public ApiResponse<UserSettingsVO> updateUserSettings(@Valid @RequestBody UserSettingsUpdateDTO settingsDTO) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            if (userId == null) {
                return ApiResponse.error(401, "未登录或认证已过期");
            }
            UserSettingsVO response = userService.updateUserSettings(userId, settingsDTO);
            return ApiResponse.success(response);
        } catch (Exception e) {
            return ApiResponse.error(500, e.getMessage());
        }
    }
}
