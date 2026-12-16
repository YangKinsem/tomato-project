package com.clock.tomato.service;

import com.clock.tomato.pojo.dto.UserLoginDTO;
import com.clock.tomato.pojo.dto.UserRegisterDTO;
import com.clock.tomato.pojo.dto.UserSettingsUpdateDTO;
import com.clock.tomato.pojo.dto.UserUpdateDTO;
import com.clock.tomato.pojo.vo.UserResponseVO;
import com.clock.tomato.pojo.vo.UserSettingsVO;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 用户注册
     * @param registerDTO 注册信息
     * @return 用户信息
     */
    UserResponseVO register(UserRegisterDTO registerDTO);
    
    /**
     * 用户登录
     * @param loginDTO 登录信息
     * @return 用户信息
     */
    UserResponseVO login(UserLoginDTO loginDTO);
    
    /**
     * 获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    UserResponseVO getUserProfile(Long userId);
    
    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param updateDTO 更新信息
     * @return 用户信息
     */
    UserResponseVO updateUserProfile(Long userId, UserUpdateDTO updateDTO);
    
    /**
     * 获取用户设置
     * @param userId 用户ID
     * @return 用户设置
     */
    UserSettingsVO getUserSettings(Long userId);
    
    /**
     * 更新用户设置
     * @param userId 用户ID
     * @param settingsDTO 设置信息
     * @return 用户设置
     */
    UserSettingsVO updateUserSettings(Long userId, UserSettingsUpdateDTO settingsDTO);
} 