package com.example.lab.dto;

import lombok.Data;

@Data
public class ReturnDTO {

    /** true=设备损坏，转入维修流程 */
    private Boolean damaged = false;

    private String faultDescription;

    private String remark;
}
