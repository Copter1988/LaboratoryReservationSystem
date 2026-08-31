package com.example.lab.controller;

import com.example.lab.common.Result;
import com.example.lab.dto.LoginDTO;
import com.example.lab.dto.PasswordDTO;
import com.example.lab.dto.ProfileDTO;
import com.example.lab.dto.RegisterDTO;
import com.example.lab.entity.User;
import com.example.lab.service.UserService;
import com.example.lab.utils.UserContext;
import com.example.lab.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(userService.login(dto));
    }

    @GetMapping("/me")
    public Result<User> me() {
        return Result.ok(userService.getMe(UserContext.getUserId()));
    }

    @PutMapping("/password")
    public Result<Void> password(@Valid @RequestBody PasswordDTO dto) {
        userService.updatePassword(UserContext.getUserId(), dto);
        return Result.ok();
    }

    @PutMapping("/profile")
    public Result<Void> profile(@RequestBody ProfileDTO dto) {
        userService.updateProfile(UserContext.getUserId(), dto);
        return Result.ok();
    }
}
