package com.example.lab.entity;

import com.example.lab.entity.enums.ReservationStatus;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
public class Reservation {
    private Long id;
    private Long userId;
    private Long equipmentId;
    private LocalDate reserveDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String reason;
    private ReservationStatus status;
    private Long auditUserId;
    private LocalDateTime auditTime;
    private String rejectReason;
    private LocalDateTime createTime;

    /** 非持久化字段：列表展示 */
    private String equipmentNo;
    private String equipmentName;
    private String username;
}
