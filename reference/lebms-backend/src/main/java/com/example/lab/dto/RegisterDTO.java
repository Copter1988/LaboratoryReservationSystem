package com.example.lab.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码长度不少于 6 位")
    private String password;

    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    private String realName;

    private String phone;
}
