package com.xxx.community.module.admin.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VolunteerAuditDTO {

    @NotNull(message = "审批状态不能为空")
    private Integer status;

    private String remark;
}
