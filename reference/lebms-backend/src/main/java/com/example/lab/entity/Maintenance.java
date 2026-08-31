package com.example.lab.entity;

import com.example.lab.entity.enums.MaintenanceStatus;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class Maintenance {
    private Long id;
    private Long equipmentId;
    private Long reportUserId;
    private String faultDescription;
    private String maintenanceReason;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String maintenanceResult;
    private MaintenanceStatus status;
    private String remark;

    /** 非持久化字段：列表展示 */
    private String equipmentNo;
    private String equipmentName;
}
