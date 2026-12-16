package com.clock.tomato.service.impl;

import com.clock.tomato.pojo.dto.UserLoginDTO;
import com.clock.tomato.pojo.dto.UserRegisterDTO;
import com.clock.tomato.pojo.dto.UserSettingsUpdateDTO;
import com.clock.tomato.pojo.dto.UserUpdateDTO;
import com.clock.tomato.pojo.po.User;
import com.clock.tomato.pojo.vo.UserResponseVO;
import com.clock.tomato.pojo.vo.UserSettingsVO;
import com.clock.tomato.repository.UserRepository;
import com.clock.tomato.service.UserService;
import com.clock.tomato.util.JwtUtil;
import com.clock.tomato.exception.CustomException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private MessageSource messageSource;
    
    @Override
    public UserResponseVO register(UserRegisterDTO registerDTO) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(registerDTO.getUsername())) {
            throw new CustomException(messageSource.getMessage("user.username.exists", null, LocaleContextHolder.getLocale()));
        }
        
        // 创建新用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        
        // 设置默认用户设置
        Map<String, Object> defaultSettings = new HashMap<>();
        defaultSettings.put("theme", "light");
        defaultSettings.put("darkMode", false);
        defaultSettings.put("fontSize", "medium");
        defaultSettings.put("sound", true);
        defaultSettings.put("language", "zh_CN");
        
        try {
            user.setSettings(objectMapper.writeValueAsString(defaultSettings));
        } catch (Exception e) {
            throw new CustomException(messageSource.getMessage("user.settings.init.failed", null, LocaleContextHolder.getLocale()));
        }
        
        User savedUser = userRepository.save(user);
        
        // 生成JWT令牌
        String token = jwtUtil.generateToken(savedUser.getId(), savedUser.getUsername());
        
        // 构建响应
        UserResponseVO responseVO = new UserResponseVO();
        responseVO.setId(savedUser.getId());
        responseVO.setUsername(savedUser.getUsername());
        responseVO.setAvatar(savedUser.getAvatar());
        responseVO.setCreatedTime(savedUser.getCreatedTime());
        responseVO.setToken(token);
        
        return responseVO;
    }
    
    @Override
    public UserResponseVO login(UserLoginDTO loginDTO) {
        // 查找用户
        User user = userRepository.findByUsername(loginDTO.getUsername())
                .orElseThrow(() -> new CustomException(messageSource.getMessage("user.login.failed", null, LocaleContextHolder.getLocale())));
        
        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new CustomException(messageSource.getMessage("user.login.failed", null, LocaleContextHolder.getLocale()));
        }
        
        // 生成JWT令牌
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        
        // 构建响应
        UserResponseVO responseVO = new UserResponseVO();
        responseVO.setId(user.getId());
        responseVO.setUsername(user.getUsername());
        responseVO.setAvatar(user.getAvatar());
        responseVO.setCreatedTime(user.getCreatedTime());
        responseVO.setToken(token);
        
        return responseVO;
    }
    
    @Override
    public UserResponseVO getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(messageSource.getMessage("user.not.exist", null, LocaleContextHolder.getLocale())));
        
        UserResponseVO responseVO = new UserResponseVO();
        responseVO.setId(user.getId());
        responseVO.setUsername(user.getUsername());
        responseVO.setAvatar(user.getAvatar());
        responseVO.setCreatedTime(user.getCreatedTime());
        
        return responseVO;
    }
    
    @Override
    public UserResponseVO updateUserProfile(Long userId, UserUpdateDTO updateDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(messageSource.getMessage("user.not.exist", null, LocaleContextHolder.getLocale())));
        
        // 更新用户信息
        if (updateDTO.getUsername() != null && !updateDTO.getUsername().trim().isEmpty()) {
            // 检查新用户名是否已被其他用户使用
            if (!updateDTO.getUsername().equals(user.getUsername()) && 
                userRepository.existsByUsername(updateDTO.getUsername())) {
                throw new CustomException(messageSource.getMessage("user.username.exists", null, LocaleContextHolder.getLocale()));
            }
            user.setUsername(updateDTO.getUsername());
        }
        
        if (updateDTO.getAvatar() != null) {
            user.setAvatar(updateDTO.getAvatar());
        }
        
        user.setUpdatedTime(LocalDateTime.now());
        User savedUser = userRepository.save(user);
        
        UserResponseVO responseVO = new UserResponseVO();
        responseVO.setId(savedUser.getId());
        responseVO.setUsername(savedUser.getUsername());
        responseVO.setAvatar(savedUser.getAvatar());
        responseVO.setCreatedTime(savedUser.getCreatedTime());
        
        return responseVO;
    }
    
    @Override
    public UserSettingsVO getUserSettings(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(messageSource.getMessage("user.not.exist", null, LocaleContextHolder.getLocale())));
        
        try {
            Map<String, Object> settings = objectMapper.readValue(user.getSettings(), Map.class);
            
            UserSettingsVO settingsVO = new UserSettingsVO();
            settingsVO.setTheme((String) settings.get("theme"));
            settingsVO.setDarkMode((Boolean) settings.get("darkMode"));
            settingsVO.setFontSize((String) settings.get("fontSize"));
            settingsVO.setSound((Boolean) settings.get("sound"));
            settingsVO.setLanguage((String) settings.get("language"));
            
            return settingsVO;
        } catch (Exception e) {
            throw new CustomException(messageSource.getMessage("user.settings.get.failed", null, LocaleContextHolder.getLocale()));
        }
    }
    
    @Override
    public UserSettingsVO updateUserSettings(Long userId, UserSettingsUpdateDTO settingsDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(messageSource.getMessage("user.not.exist", null, LocaleContextHolder.getLocale())));
        
        try {
            // 获取当前设置
            Map<String, Object> currentSettings = objectMapper.readValue(user.getSettings(), Map.class);
            
            // 更新设置
            if (settingsDTO.getTheme() != null) {
                currentSettings.put("theme", settingsDTO.getTheme());
            }
            if (settingsDTO.getDarkMode() != null) {
                currentSettings.put("darkMode", settingsDTO.getDarkMode());
            }
            if (settingsDTO.getFontSize() != null) {
                currentSettings.put("fontSize", settingsDTO.getFontSize());
            }
            if (settingsDTO.getSound() != null) {
                currentSettings.put("sound", settingsDTO.getSound());
            }
            if (settingsDTO.getLanguage() != null) {
                currentSettings.put("language", settingsDTO.getLanguage());
            }
            
            // 保存更新后的设置
            user.setSettings(objectMapper.writeValueAsString(currentSettings));
            user.setUpdatedTime(LocalDateTime.now());
            userRepository.save(user);
            
            // 构建响应
            UserSettingsVO settingsVO = new UserSettingsVO();
            settingsVO.setTheme((String) currentSettings.get("theme"));
            settingsVO.setDarkMode((Boolean) currentSettings.get("darkMode"));
            settingsVO.setFontSize((String) currentSettings.get("fontSize"));
            settingsVO.setSound((Boolean) currentSettings.get("sound"));
            settingsVO.setLanguage((String) currentSettings.get("language"));
            
            return settingsVO;
        } catch (Exception e) {
            throw new CustomException(messageSource.getMessage("user.settings.update.failed", null, LocaleContextHolder.getLocale()));
        }
    }
} 