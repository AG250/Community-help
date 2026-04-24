package com.xxx.community.module.admin.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActivityAuditDTO {

    @NotNull(message = "审批状态不能为空")
    private Integer auditStatus;

    private String auditRemark;
}
