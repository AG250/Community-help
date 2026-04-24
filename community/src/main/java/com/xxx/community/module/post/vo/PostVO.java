package com.xxx.community.module.post.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import com.xxx.community.module.comment.vo.CommentVO;

@Data
@Schema(description = "帖子VO")
public class PostVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userNickname;

    @Schema(description = "用户头像")
    private String userAvatarUrl;

    @Schema(description = "帖子标题")
    private String title;

    @Schema(description = "帖子内容")
    private String content;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "浏览次数")
    private Integer viewCount;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "发布时间")
    private LocalDateTime createTime;

    @Schema(description = "是否置顶")
    private Integer isTop;

    @Schema(description = "是否已点赞")
    private Boolean isLiked;

    @Schema(description = "封面图片")
    private String coverImage;

    @Schema(description = "评论列表")
    private List<CommentVO> comments;

    public void setLiked(Boolean liked) {
        this.isLiked = liked;
    }

    public Boolean getLiked() {
        return isLiked;
    }
}
