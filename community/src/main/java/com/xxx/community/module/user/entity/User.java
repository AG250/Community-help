package com.xxx.community.module.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库中的user表
 */
@Data
@TableName("user")
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 微信openid */
    private String openid;

    /** 用户名 */
    private String username;

    /** 密码（加密存储） */
    private String password;

    /** 用户昵称 */
    private String nickname;

    /** 真实姓名 */
    private String realName;

    /** 手机号 */
    private String phone;

    /** 头像URL */
    private String avatarUrl;

    /** 所属社区ID */
    private Long communityId;

    /** 角色：0居民 1志愿者 2社区管理员 3平台管理员 */
    private Integer role;

    /** 身份证号 */
    private String idCard;

    /** 志愿者认证状态：0未认证 1认证中 2已通过 3未通过 */
    private Integer volunteerStatus;

    /** 志愿者申请时间 */
    private LocalDateTime volunteerApplyTime;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
