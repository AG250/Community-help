package com.xxx.community.module.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxx.community.common.exception.BusinessException;
import com.xxx.community.interceptor.UserHolder;
import com.xxx.community.module.activity.entity.VolunteerActivity;
import com.xxx.community.module.activity.mapper.VolunteerActivityMapper;
import com.xxx.community.module.admin.dto.ActivityAuditDTO;
import com.xxx.community.module.admin.dto.VolunteerAuditDTO;
import com.xxx.community.module.admin.service.AdminService;
import com.xxx.community.module.admin.vo.ActivityAuditVO;
import com.xxx.community.module.admin.vo.DashboardStatsVO;
import com.xxx.community.module.admin.vo.VolunteerAuditVO;
import com.xxx.community.module.post.entity.Post;
import com.xxx.community.module.post.mapper.PostMapper;
import com.xxx.community.module.post.vo.PostVO;
import com.xxx.community.module.user.entity.User;
import com.xxx.community.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final VolunteerActivityMapper activityMapper;
    private final UserMapper userMapper;
    private final PostMapper postMapper;

    @Override
    public DashboardStatsVO getDashboardStats() {
        DashboardStatsVO stats = new DashboardStatsVO();

        // 统计用户总数
        stats.setTotalUsers(userMapper.selectCount(null));

        // 统计活动总数
        stats.setTotalActivities(activityMapper.selectCount(null));

        // 统计待审批活动数
        LambdaQueryWrapper<VolunteerActivity> activityWrapper = new LambdaQueryWrapper<>();
        activityWrapper.eq(VolunteerActivity::getAuditStatus, 0);
        stats.setPendingActivities(activityMapper.selectCount(activityWrapper));

        // 统计待审批志愿者数
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getVolunteerStatus, 1);
        stats.setPendingVolunteers(userMapper.selectCount(userWrapper));

        // 统计帖子总数
        stats.setTotalPosts(postMapper.selectCount(null));

        // 统计失物招领总数
        stats.setTotalLostItems(0L);

        return stats;
    }

    @Override
    public IPage<ActivityAuditVO> getPendingActivities(Long current, Long size) {
        LambdaQueryWrapper<VolunteerActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VolunteerActivity::getAuditStatus, 0)
                .orderByDesc(VolunteerActivity::getCreateTime);

        Page<VolunteerActivity> page = new Page<>(current, size);
        IPage<VolunteerActivity> activityPage = activityMapper.selectPage(page, wrapper);

        return activityPage.convert(this::convertToActivityAuditVO);
    }

    @Override
    public IPage<ActivityAuditVO> getActivityAuditList(Integer auditStatus, Long current, Long size) {
        LambdaQueryWrapper<VolunteerActivity> wrapper = new LambdaQueryWrapper<>();
        if (auditStatus != null) {
            wrapper.eq(VolunteerActivity::getAuditStatus, auditStatus);
        }
        wrapper.orderByDesc(VolunteerActivity::getCreateTime);

        Page<VolunteerActivity> page = new Page<>(current, size);
        IPage<VolunteerActivity> activityPage = activityMapper.selectPage(page, wrapper);

        return activityPage.convert(this::convertToActivityAuditVO);
    }

    private ActivityAuditVO convertToActivityAuditVO(VolunteerActivity activity) {
        ActivityAuditVO vo = new ActivityAuditVO();
        BeanUtils.copyProperties(activity, vo);

        // 查询创建者信息
        User creator = userMapper.selectById(activity.getCreatorId());
        if (creator != null) {
            vo.setCreatorNickname(creator.getNickname());
            vo.setCreatorPhone(creator.getPhone());
        }

        // 查询审批人信息
        if (activity.getAuditorId() != null) {
            User auditor = userMapper.selectById(activity.getAuditorId());
            if (auditor != null) {
                vo.setAuditorNickname(auditor.getNickname());
            }
        }

        return vo;
    }

    @Override
    @Transactional
    public void auditActivity(Long activityId, ActivityAuditDTO dto) {
        VolunteerActivity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        if (activity.getAuditStatus() != 0) {
            throw new BusinessException("该活动已审批，不能重复审批");
        }

        LambdaUpdateWrapper<VolunteerActivity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(VolunteerActivity::getId, activityId)
                .set(VolunteerActivity::getAuditStatus, dto.getAuditStatus())
                .set(VolunteerActivity::getAuditRemark, dto.getAuditRemark())
                .set(VolunteerActivity::getAuditorId, UserHolder.getUserId())
                .set(VolunteerActivity::getAuditTime, LocalDateTime.now());

        activityMapper.update(null, wrapper);
    }

    @Override
    public IPage<VolunteerAuditVO> getPendingVolunteers(Long current, Long size) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getVolunteerStatus, 1)
                .orderByDesc(User::getVolunteerApplyTime);

        Page<User> page = new Page<>(current, size);
        IPage<User> userPage = userMapper.selectPage(page, wrapper);

        return userPage.convert(this::convertToVolunteerAuditVO);
    }

    @Override
    public IPage<VolunteerAuditVO> getVolunteerList(Integer status, Long current, Long size) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(User::getVolunteerStatus, status);
        } else {
            // 默认查询所有已申请的用户（状态不为0）
            wrapper.ne(User::getVolunteerStatus, 0);
        }
        wrapper.orderByDesc(User::getVolunteerApplyTime);

        Page<User> page = new Page<>(current, size);
        IPage<User> userPage = userMapper.selectPage(page, wrapper);

        return userPage.convert(this::convertToVolunteerAuditVO);
    }

    private VolunteerAuditVO convertToVolunteerAuditVO(User user) {
        VolunteerAuditVO vo = new VolunteerAuditVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    @Override
    @Transactional
    public void auditVolunteer(Long userId, VolunteerAuditDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (user.getVolunteerStatus() != 1) {
            throw new BusinessException("该用户未申请志愿者或已审批");
        }

        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(User::getId, userId)
                .set(User::getVolunteerStatus, dto.getStatus());

        // 如果通过，设置角色为志愿者
        if (dto.getStatus() == 2) {
            wrapper.set(User::getRole, 1);
        }

        userMapper.update(null, wrapper);
    }

    @Override
    public IPage<PostVO> getPostList(Long current, Long size, String keyword) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Post::getTitle, keyword)
                    .or()
                    .like(Post::getContent, keyword);
        }
        wrapper.orderByDesc(Post::getIsTop)
                .orderByDesc(Post::getCreateTime);

        Page<Post> page = new Page<>(current, size);
        IPage<Post> postPage = postMapper.selectPage(page, wrapper);

        return postPage.convert(this::convertToPostVO);
    }

    private PostVO convertToPostVO(Post post) {
        PostVO vo = new PostVO();
        BeanUtils.copyProperties(post, vo);

        // 查询作者信息
        User user = userMapper.selectById(post.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
            vo.setUserAvatarUrl(user.getAvatarUrl());
        }

        return vo;
    }

    @Override
    @Transactional
    public void topPost(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        // 先将所有已置顶的帖子取消置顶
        LambdaUpdateWrapper<Post> untopWrapper = new LambdaUpdateWrapper<>();
        untopWrapper.eq(Post::getIsTop, 1)
                .set(Post::getIsTop, 0);
        postMapper.update(null, untopWrapper);

        // 置顶当前帖子
        LambdaUpdateWrapper<Post> topWrapper = new LambdaUpdateWrapper<>();
        topWrapper.eq(Post::getId, postId)
                .set(Post::getIsTop, 1);
        postMapper.update(null, topWrapper);
    }

    @Override
    public void untopPost(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        LambdaUpdateWrapper<Post> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Post::getId, postId)
                .set(Post::getIsTop, 0);
        postMapper.update(null, wrapper);
    }

    @Override
    public void deletePost(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        postMapper.deleteById(postId);
    }
}
