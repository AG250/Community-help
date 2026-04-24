package com.xxx.community.module.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 实名认证DTO
 * 用于接收实名认证请求参数
 */
@Data
@Schema(description = "实名认证DTO")
public class RealNameAuthDTO {

    @Schema(description = "真实姓名", example = "张三")
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @Schema(description = "身份证号", example = "110101199001011234")
    @NotBlank(message = "身份证号不能为空")
    private String idCard;
}
