package com.example.lab.entity;

import com.example.lab.entity.enums.BorrowStatus;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class BorrowRecord {
    private Long id;
    private Long reservationId;
    private Long equipmentId;
    private Long userId;
    private LocalDateTime borrowTime;
    private LocalDateTime expectedReturnTime;
    private LocalDateTime actualReturnTime;
    private Long borrowOperator;
    private Long returnOperator;
    private BorrowStatus status;
    private String remark;
    private LocalDateTime createTime;

    /** 非持久化字段：列表展示 */
    private String equipmentNo;
    private String equipmentName;
    private String username;
}
