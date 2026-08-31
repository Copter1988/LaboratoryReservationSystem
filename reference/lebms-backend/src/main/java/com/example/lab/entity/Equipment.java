package com.example.lab.entity;

import com.example.lab.entity.enums.EquipmentStatus;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class Equipment {
    private Long id;
    private String equipmentNo;
    private String equipmentName;
    private Long categoryId;
    private Long laboratoryId;
    private String brand;
    private String model;
    private String description;
    private EquipmentStatus status;
    private String imageUrl;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 非持久化字段：列表/详情关联展示 */
    private String categoryName;
    private String labName;
}
