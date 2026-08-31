package com.example.lab.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class OperationLog {
    private Long id;
    private Long userId;
    private String operation;
    private String module;
    private String ip;
    private LocalDateTime createTime;

    /** 非持久化字段：列表展示 */
    private String username;
}
