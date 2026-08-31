package com.example.lab.entity.enums;

/**
 * 设备状态机（设计书 3.5 节）
 */
public enum EquipmentStatus {
    AVAILABLE,   // 可用
    RESERVED,    // 已预约
    BORROWED,    // 借用中
    MAINTENANCE, // 维修中
    DISABLED     // 停用
}
