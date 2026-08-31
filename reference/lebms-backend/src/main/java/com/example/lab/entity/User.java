package com.example.lab.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class User {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    private Long roleId;
    private Integer status;
    private LocalDateTime createTime;

    /** 非持久化字段：登录查询时关联 role 表带出 */
    private String roleName;
}
