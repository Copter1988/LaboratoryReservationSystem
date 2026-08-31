package com.example.lab.service;

import com.example.lab.dto.LoginDTO;
import com.example.lab.dto.PasswordDTO;
import com.example.lab.dto.ProfileDTO;
import com.example.lab.dto.RegisterDTO;
import com.example.lab.entity.User;
import com.example.lab.vo.LoginVO;

public interface UserService {

    void register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    User getMe(Long userId);

    void updatePassword(Long userId, PasswordDTO dto);

    void updateProfile(Long userId, ProfileDTO dto);
}
