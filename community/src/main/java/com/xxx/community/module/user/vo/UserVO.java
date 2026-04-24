package com.xxx.community.module.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户信息VO
 * 用于返回用户详细信息
 */
@Data
@Schema(description = "用户信息VO")
public class UserVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像URL")
    private String avatarUrl;

    @Schema(description = "角色：0居民 1志愿者 2社区管理员 3平台管理员")
    private Integer role;

    @Schema(description = "志愿者认证状态：0未认证 1认证中 2已认证")
    private Integer volunteerStatus;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
