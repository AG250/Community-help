package com.xxx.community.module.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户注册DTO
 * 用于接收注册请求参数
 */
@Data
@Schema(description = "用户注册DTO")
public class RegisterDTO {

    @Schema(description = "用户名", example = "user1")
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "密码", example = "123456")
    @NotBlank(message = "密码不能为空")
    private String password;

    @Schema(description = "昵称", example = "用户昵称")
    private String nickname;
}
