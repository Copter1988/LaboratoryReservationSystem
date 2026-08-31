package com.example.lab.service.impl;

import com.example.lab.common.BusinessException;
import com.example.lab.dto.LoginDTO;
import com.example.lab.dto.PasswordDTO;
import com.example.lab.dto.ProfileDTO;
import com.example.lab.dto.RegisterDTO;
import com.example.lab.entity.OperationLog;
import com.example.lab.entity.User;
import com.example.lab.mapper.OperationLogMapper;
import com.example.lab.mapper.UserMapper;
import com.example.lab.service.UserService;
import com.example.lab.utils.JwtUtil;
import com.example.lab.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Override
    public void register(RegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        if (userMapper.countByUsername(dto.getUsername()) > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setRoleId(1L); // 默认角色：学生用户
        userMapper.insert(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.findByUsername(dto.getUsername());
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getRoleName());

        OperationLog log = new OperationLog();
        log.setUserId(user.getId());
        log.setOperation("用户登录");
        log.setModule("认证");
        operationLogMapper.insert(log);

        return new LoginVO(token, user.getId(), user.getUsername(), user.getRealName(), user.getRoleName());
    }

    @Override
    public User getMe(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(null);
        return user;
    }

    @Override
    public void updatePassword(Long userId, PasswordDTO dto) {
        User user = userMapper.findById(userId);
        if (user == null || !passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(dto.getNewPassword()));
    }

    @Override
    public void updateProfile(Long userId, ProfileDTO dto) {
        User user = new User();
        user.setId(userId);
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        userMapper.updateProfile(user);
    }
}
