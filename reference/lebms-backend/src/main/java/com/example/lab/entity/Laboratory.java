package com.example.lab.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class Laboratory {
    private Long id;
    private String labName;
    private String location;
    private Long managerId;
    private Integer status;
    private LocalDateTime createTime;
}
