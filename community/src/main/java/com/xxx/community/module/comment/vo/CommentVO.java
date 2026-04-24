package com.xxx.community.module.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "评论VO")
public class CommentVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "评论ID")
    private Long id;

    @Schema(description = "帖子ID")
    private Long postId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userNickname;

    @Schema(description = "用户头像")
    private String userAvatarUrl;

    @Schema(description = "作者昵称（兼容字段）")
    private String authorName;

    @Schema(description = "作者头像（兼容字段）")
    private String authorAvatar;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "父评论ID")
    private Long parentId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "子评论列表")
    private List<CommentVO> children;

    public void setUserNickname(String userNickname) {
        this.userNickname = userNickname;
        this.authorName = userNickname;
    }

    public void setUserAvatarUrl(String userAvatarUrl) {
        this.userAvatarUrl = userAvatarUrl;
        this.authorAvatar = userAvatarUrl;
    }
}
