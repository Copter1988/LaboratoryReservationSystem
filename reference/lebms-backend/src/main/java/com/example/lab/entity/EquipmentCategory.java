package com.example.lab.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class EquipmentCategory {
    private Long id;
    private String categoryName;
    private String description;
    private LocalDateTime createTime;
}
