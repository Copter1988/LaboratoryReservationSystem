package com.example.lab.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class AuditDTO {

    /** true=通过，false=拒绝 */
    @NotNull(message = "审核结果不能为空")
    private Boolean approved;

    private String rejectReason;
}
