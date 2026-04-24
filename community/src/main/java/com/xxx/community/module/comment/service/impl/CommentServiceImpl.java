package com.xxx.community.module.comment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xxx.community.common.exception.BusinessException;
import com.xxx.community.common.utils.PageResult;
import com.xxx.community.interceptor.UserHolder;
import com.xxx.community.module.comment.dto.CommentDTO;
import com.xxx.community.module.comment.entity.Comment;
import com.xxx.community.module.comment.mapper.CommentMapper;
import com.xxx.community.module.comment.service.CommentService;
import com.xxx.community.module.comment.vo.CommentVO;
import com.xxx.community.module.post.entity.Post;
import com.xxx.community.module.post.mapper.PostMapper;
import com.xxx.community.module.user.entity.User;
import com.xxx.community.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final UserMapper userMapper;

    @Override
    public IPage<CommentVO> getCommentPage(Long postId, Long current, Long size) {
        Page<Comment> page = PageResult.buildPage(current, size);

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getPostId, postId)
                .isNull(Comment::getParentId)
                .orderByDesc(Comment::getCreateTime);

        IPage<Comment> commentPage = commentMapper.selectPage(page, wrapper);
        List<Comment> records = commentPage.getRecords();

        if (records.isEmpty()) {
            return commentPage.convert(comment -> {
                CommentVO vo = new CommentVO();
                BeanUtils.copyProperties(comment, vo);
                return vo;
            });
        }

        // ========================
        // 1. 一级评论用户信息
        // ========================
        Set<Long> userIds = records.stream()
                .map(Comment::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> userNicknameMap;
        final Map<Long, String> userAvatarMap;

        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);

            userNicknameMap = users.stream()
                    .filter(u -> u != null && u.getNickname() != null)
                    .collect(Collectors.toMap(User::getId, User::getNickname));

            userAvatarMap = users.stream()
                    .filter(u -> u != null && u.getAvatarUrl() != null)
                    .collect(Collectors.toMap(User::getId, User::getAvatarUrl));
        } else {
            userNicknameMap = Collections.emptyMap();
            userAvatarMap = Collections.emptyMap();
        }

        // ========================
        // 2. 查询子评论
        // ========================
        List<Long> commentIds = records.stream()
                .map(Comment::getId)
                .collect(Collectors.toList());

        final List<Comment> allChildren = commentIds.isEmpty()
                ? Collections.emptyList()
                : commentMapper.selectList(
                new LambdaQueryWrapper<Comment>()
                        .in(Comment::getParentId, commentIds)
                        .orderByAsc(Comment::getCreateTime)
        );

        // ========================
        // 3. 子评论用户信息
        // ========================
        Set<Long> childUserIds = allChildren.stream()
                .map(Comment::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> childUserNicknameMap;
        final Map<Long, String> childUserAvatarMap;

        if (!childUserIds.isEmpty()) {
            List<User> childUsers = userMapper.selectBatchIds(childUserIds);

            childUserNicknameMap = childUsers.stream()
                    .filter(u -> u != null && u.getNickname() != null)
                    .collect(Collectors.toMap(User::getId, User::getNickname));

            childUserAvatarMap = childUsers.stream()
                    .filter(u -> u != null && u.getAvatarUrl() != null)
                    .collect(Collectors.toMap(User::getId, User::getAvatarUrl));
        } else {
            childUserNicknameMap = Collections.emptyMap();
            childUserAvatarMap = Collections.emptyMap();
        }

        // ========================
        // 4. parentId -> children
        // ========================
        final Map<Long, List<Comment>> childrenMap = allChildren.stream()
                .collect(Collectors.groupingBy(Comment::getParentId));

        // ========================
        // 5. 转 VO
        // ========================
        return commentPage.convert(comment -> {
            CommentVO vo = new CommentVO();
            BeanUtils.copyProperties(comment, vo);

            vo.setUserNickname(userNicknameMap.get(comment.getUserId()));
            vo.setUserAvatarUrl(userAvatarMap.get(comment.getUserId()));

            List<Comment> children = childrenMap.get(comment.getId());
            if (children != null && !children.isEmpty()) {
                List<CommentVO> childVos = children.stream().map(child -> {
                    CommentVO childVo = new CommentVO();
                    BeanUtils.copyProperties(child, childVo);

                    childVo.setUserNickname(childUserNicknameMap.get(child.getUserId()));
                    childVo.setUserAvatarUrl(childUserAvatarMap.get(child.getUserId()));

                    return childVo;
                }).collect(Collectors.toList());

                vo.setChildren(childVos);
            }

            return vo;
        });
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addComment(CommentDTO dto) {
        Long userId = UserHolder.getUserId();

        // 检查是否实名认证
        User currentUser = userMapper.selectById(userId);
        if (currentUser == null || currentUser.getRealName() == null || currentUser.getIdCard() == null) {
            throw new BusinessException("请先完成实名认证才能评论");
        }

        Post post = postMapper.selectById(dto.getPostId());
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        if (dto.getParentId() != null) {
            Comment parent = commentMapper.selectById(dto.getParentId());
            if (parent == null) {
                throw new BusinessException("父评论不存在");
            }
            if (!parent.getPostId().equals(dto.getPostId())) {
                throw new BusinessException("父评论不属于该帖子");
            }
        }

        Comment comment = new Comment();
        comment.setPostId(dto.getPostId());
        comment.setUserId(userId);
        comment.setContent(dto.getContent());
        comment.setParentId(dto.getParentId());

        commentMapper.insert(comment);

        // 更新帖子评论数 - 使用实时统计确保准确性
        updatePostCommentCount(dto.getPostId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long commentId) {
        Long userId = UserHolder.getUserId();

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }

        // 检查权限：只能删除自己的评论
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该评论");
        }

        Long postId = comment.getPostId();

        // 删除该评论的所有子评论
        commentMapper.delete(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getParentId, commentId));

        // 删除评论
        commentMapper.deleteById(commentId);

        // 更新帖子评论数
        updatePostCommentCount(postId);
    }

    /**
     * 更新帖子评论数 - 实时统计确保准确性
     */
    private void updatePostCommentCount(Long postId) {
        // 统计该帖子的所有评论数（包含子评论）
        Long commentCount = commentMapper.selectCount(
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getPostId, postId)
        );

        Post post = new Post();
        post.setId(postId);
        post.setCommentCount(commentCount.intValue());
        postMapper.updateById(post);
    }
}
