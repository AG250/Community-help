package com.xxx.community.module.lost.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "失物招领状态更新DTO")
public class LostItemUpdateStatusDTO {

    @Schema(description = "状态：0待认领 1已认领 2已过期")
    @NotNull(message = "状态不能为空")
    private Integer status;
}
