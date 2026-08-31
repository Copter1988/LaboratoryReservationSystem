package com.example.lab.entity.enums;

/**
 * 预约状态
 */
public enum ReservationStatus {
    PENDING,   // 待审核
    APPROVED,  // 已通过
    REJECTED,  // 已拒绝
    CANCELLED, // 已取消
    COMPLETED  // 已完成
}
