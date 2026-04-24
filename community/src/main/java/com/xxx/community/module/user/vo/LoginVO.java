package com.xxx.community.module.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户登录返回VO
 * 用于返回登录结果
 */
@Data
@Schema(description = "用户登录返回VO")
public class LoginVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像URL")
    private String avatarUrl;

    @Schema(description = "角色：0居民 1志愿者 2社区管理员 3平台管理员")
    private Integer role;

    @Schema(description = "JWT令牌")
    private String token;
}
