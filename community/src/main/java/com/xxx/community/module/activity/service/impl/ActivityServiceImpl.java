package com.xxx.community.module.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xxx.community.common.exception.BusinessException;
import com.xxx.community.common.utils.PageResult;
import com.xxx.community.interceptor.UserHolder;
import com.xxx.community.module.activity.dto.ActivityPublishDTO;
import com.xxx.community.module.activity.dto.ActivitySignupDTO;
import com.xxx.community.module.activity.entity.VolunteerActivity;
import com.xxx.community.module.activity.entity.VolunteerSignup;
import com.xxx.community.module.activity.mapper.VolunteerActivityMapper;
import com.xxx.community.module.activity.mapper.VolunteerSignupMapper;
import com.xxx.community.module.activity.service.ActivityService;
import com.xxx.community.module.activity.vo.ActivityVO;
import com.xxx.community.module.category.entity.Category;
import com.xxx.community.module.category.mapper.CategoryMapper;
import com.xxx.community.module.user.entity.User;
import com.xxx.community.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final VolunteerActivityMapper activityMapper;
    private final VolunteerSignupMapper signupMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public IPage<ActivityVO> getActivityPage(Long categoryId, Integer status, Long current, Long size, String keyword) {
        Page<VolunteerActivity> page = PageResult.buildPage(current, size);

        LambdaQueryWrapper<VolunteerActivity> wrapper = new LambdaQueryWrapper<>();
        // 只查询已通过审批的活动
        wrapper.eq(VolunteerActivity::getAuditStatus, 1);
        if (categoryId != null) {
            wrapper.eq(VolunteerActivity::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(VolunteerActivity::getStatus, status);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(VolunteerActivity::getTitle, keyword)
                    .or()
                    .like(VolunteerActivity::getContent, keyword));
        }
        wrapper.orderByDesc(VolunteerActivity::getCreateTime);

        IPage<VolunteerActivity> activityPage = activityMapper.selectPage(page, wrapper);

        List<VolunteerActivity> records = activityPage.getRecords();
        if (records.isEmpty()) {
            return activityPage.convert(activity -> {
                ActivityVO vo = new ActivityVO();
                BeanUtils.copyProperties(activity, vo);
                return vo;
            });
        }

        // ========================
        // 1. creatorMap
        // ========================
        final Map<Long, String> creatorMap = Optional.of(
                        records.stream()
                                .map(VolunteerActivity::getCreatorId)
                                .filter(Objects::nonNull)
                                .collect(Collectors.toSet())
                ).filter(ids -> !ids.isEmpty())
                .map(ids -> userMapper.selectBatchIds(ids).stream()
                        .filter(user -> user != null && user.getNickname() != null)
                        .collect(Collectors.toMap(User::getId, User::getNickname))
                ).orElse(Collections.emptyMap());

        // ========================
        // 2. categoryMap
        // ========================
        final Map<Long, String> categoryMap = Optional.of(
                        records.stream()
                                .map(VolunteerActivity::getCategoryId)
                                .filter(Objects::nonNull)
                                .collect(Collectors.toSet())
                ).filter(ids -> !ids.isEmpty())
                .map(ids -> categoryMapper.selectBatchIds(ids).stream()
                        .filter(category -> category != null && category.getName() != null)
                        .collect(Collectors.toMap(Category::getId, Category::getName))
                ).orElse(Collections.emptyMap());

        // ========================
        // 3. signupCountMap
        // ========================
        final List<Long> activityIds = records.stream()
                .map(VolunteerActivity::getId)
                .collect(Collectors.toList());

        final Map<Long, Long> signupCountMap = activityIds.isEmpty()
                ? Collections.emptyMap()
                : Optional.ofNullable(signupMapper.selectList(
                        new LambdaQueryWrapper<VolunteerSignup>()
                                .in(VolunteerSignup::getActivityId, activityIds)
                                .eq(VolunteerSignup::getStatus, 0)
                )).orElse(Collections.emptyList())
                .stream()
                .collect(Collectors.groupingBy(
                        VolunteerSignup::getActivityId,
                        Collectors.counting()
                ));

        // ========================
        // 4. signupStatusMap（是否已报名）
        // ========================
        final Long currentUserId = UserHolder.getUserId();
        final Map<Long, Boolean> signupStatusMap;

        if (currentUserId != null && !activityIds.isEmpty()) {
            List<Long> signedIds = signupMapper.selectList(
                    new LambdaQueryWrapper<VolunteerSignup>()
                            .in(VolunteerSignup::getActivityId, activityIds)
                            .eq(VolunteerSignup::getUserId, currentUserId)
                            .eq(VolunteerSignup::getStatus, 0)
            ).stream().map(VolunteerSignup::getActivityId).collect(Collectors.toList());

            final Set<Long> signedSet = new HashSet<>(signedIds);

            signupStatusMap = records.stream()
                    .collect(Collectors.toMap(
                            VolunteerActivity::getId,
                            a -> signedSet.contains(a.getId())
                    ));
        } else {
            signupStatusMap = Collections.emptyMap();
        }

        // ========================
        // 5. 转 VO
        // ========================
        return activityPage.convert(activity -> {
            ActivityVO vo = new ActivityVO();
            BeanUtils.copyProperties(activity, vo);

            vo.setCreatorNickname(creatorMap.get(activity.getCreatorId()));
            vo.setCategoryName(categoryMap.get(activity.getCategoryId()));
            vo.setSignupCount(signupCountMap.getOrDefault(activity.getId(), 0L).intValue());
            vo.setSignedUp(signupStatusMap.getOrDefault(activity.getId(), false));

            return vo;
        });
    }

    @Override
    public ActivityVO getActivityDetail(Long id) {
        VolunteerActivity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        // 检查活动是否已通过审批
        if (activity.getAuditStatus() != 1) {
            throw new BusinessException("活动暂未上架");
        }

        ActivityVO vo = new ActivityVO();
        BeanUtils.copyProperties(activity, vo);

        User creator = userMapper.selectById(activity.getCreatorId());
        if (creator != null) {
            vo.setCreatorNickname(creator.getNickname());
        }

        Category category = categoryMapper.selectById(activity.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        Long signupCount = signupMapper.selectCount(
                new LambdaQueryWrapper<VolunteerSignup>()
                        .eq(VolunteerSignup::getActivityId, id)
                        .eq(VolunteerSignup::getStatus, 0)
        );
        vo.setSignupCount(signupCount.intValue());

        Long currentUserId = UserHolder.getUserId();
        if (currentUserId != null) {
            Long count = signupMapper.selectCount(
                    new LambdaQueryWrapper<VolunteerSignup>()
                            .eq(VolunteerSignup::getActivityId, id)
                            .eq(VolunteerSignup::getUserId, currentUserId)
                            .eq(VolunteerSignup::getStatus, 0)
            );
            vo.setSignedUp(count > 0);
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishActivity(ActivityPublishDTO dto) {
        UserHolder.UserInfo userInfo = UserHolder.getUser();
        if (userInfo.getRole() != 1 && userInfo.getRole() != 2 && userInfo.getRole() != 3) {
            throw new BusinessException("只有志愿者或管理员才能发布活动");
        }

        // 检查是否实名认证
        User currentUser = userMapper.selectById(userInfo.getId());
        if (currentUser == null || currentUser.getRealName() == null || currentUser.getIdCard() == null) {
            throw new BusinessException("请先完成实名认证才能发布活动");
        }

        VolunteerActivity activity = new VolunteerActivity();
        activity.setTitle(dto.getTitle());
        activity.setContent(dto.getContent());
        activity.setCoverImg(dto.getCoverImg());
        activity.setLocation(dto.getLocation());
        activity.setStartTime(dto.getStartTime());
        activity.setEndTime(dto.getEndTime());
        activity.setMaxPeople(dto.getMaxPeople());
        activity.setCreatorId(userInfo.getId());
        activity.setCategoryId(dto.getCategoryId());
        activity.setStatus(0);
        // 默认待审批状态
        activity.setAuditStatus(0);

        activityMapper.insert(activity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signupActivity(ActivitySignupDTO dto) {
        Long userId = UserHolder.getUserId();

        User user = userMapper.selectById(userId);
        if (user.getVolunteerStatus() != 2) {
            throw new BusinessException("只有认证志愿者才能报名活动");
        }

        VolunteerActivity activity = activityMapper.selectById(dto.getActivityId());
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        if (activity.getStatus() == 2) {
            throw new BusinessException("活动已结束");
        }

        Long count = signupMapper.selectCount(
                new LambdaQueryWrapper<VolunteerSignup>()
                        .eq(VolunteerSignup::getActivityId, dto.getActivityId())
                        .eq(VolunteerSignup::getUserId, userId)
                        .ne(VolunteerSignup::getStatus, 2)
        );
        if (count > 0) {
            throw new BusinessException("您已报名过该活动");
        }

        Long currentCount = signupMapper.selectCount(
                new LambdaQueryWrapper<VolunteerSignup>()
                        .eq(VolunteerSignup::getActivityId, dto.getActivityId())
                        .eq(VolunteerSignup::getStatus, 0)
        );
        if (currentCount >= activity.getMaxPeople()) {
            throw new BusinessException("活动报名人数已满");
        }

        VolunteerSignup signup = new VolunteerSignup();
        signup.setActivityId(dto.getActivityId());
        signup.setUserId(userId);
        signup.setStatus(0);

        signupMapper.insert(signup);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelSignup(Long activityId) {
        Long userId = UserHolder.getUserId();

        LambdaQueryWrapper<VolunteerSignup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VolunteerSignup::getActivityId, activityId)
                .eq(VolunteerSignup::getUserId, userId)
                .eq(VolunteerSignup::getStatus, 0);

        VolunteerSignup signup = signupMapper.selectOne(wrapper);
        if (signup == null) {
            throw new BusinessException("您未报名该活动");
        }

        // 物理删除报名记录
        signupMapper.deleteById(signup.getId());
    }

    @Override
    public List<ActivityVO> getLatestActivities(Integer limit) {
        Page<VolunteerActivity> page = new Page<>(1, limit);

        LambdaQueryWrapper<VolunteerActivity> wrapper = new LambdaQueryWrapper<>();
        // 只查询已通过审批的活动
        wrapper.eq(VolunteerActivity::getAuditStatus, 1);
        wrapper.orderByDesc(VolunteerActivity::getCreateTime);

        IPage<VolunteerActivity> activityPage = activityMapper.selectPage(page, wrapper);
        List<VolunteerActivity> records = activityPage.getRecords();

        if (records.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> creatorIds = records.stream()
                .map(VolunteerActivity::getCreatorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> creatorMap = creatorIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectBatchIds(creatorIds).stream()
                .filter(u -> u != null && u.getNickname() != null)
                .collect(Collectors.toMap(User::getId, User::getNickname));

        Set<Long> categoryIds = records.stream()
                .map(VolunteerActivity::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> categoryMap = categoryIds.isEmpty()
                ? Collections.emptyMap()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                .filter(c -> c != null && c.getName() != null)
                .collect(Collectors.toMap(Category::getId, Category::getName));

        List<Long> activityIds = records.stream()
                .map(VolunteerActivity::getId)
                .collect(Collectors.toList());

        final Map<Long, Long> signupCountMap = activityIds.isEmpty()
                ? Collections.emptyMap()
                : signupMapper.selectList(
                        new LambdaQueryWrapper<VolunteerSignup>()
                                .in(VolunteerSignup::getActivityId, activityIds)
                                .eq(VolunteerSignup::getStatus, 0)
                ).stream()
                .collect(Collectors.groupingBy(
                        VolunteerSignup::getActivityId,
                        Collectors.counting()
                ));

        return records.stream().map(activity -> {
            ActivityVO vo = new ActivityVO();
            BeanUtils.copyProperties(activity, vo);

            vo.setCreatorNickname(creatorMap.get(activity.getCreatorId()));
            vo.setCategoryName(categoryMap.get(activity.getCategoryId()));
            vo.setSignupCount(signupCountMap.getOrDefault(activity.getId(), 0L).intValue());

            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<ActivityVO> getUserActivities(Long userId) {
        // 获取用户报名的所有活动ID
        LambdaQueryWrapper<VolunteerSignup> signupWrapper = new LambdaQueryWrapper<>();
        signupWrapper.eq(VolunteerSignup::getUserId, userId)
                .eq(VolunteerSignup::getStatus, 0)
                .orderByDesc(VolunteerSignup::getCreateTime);

        List<VolunteerSignup> signups = signupMapper.selectList(signupWrapper);
        if (signups.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> activityIds = signups.stream()
                .map(VolunteerSignup::getActivityId)
                .collect(Collectors.toList());

        // 查询活动详情
        List<VolunteerActivity> activities = activityMapper.selectBatchIds(activityIds);
        if (activities.isEmpty()) {
            return Collections.emptyList();
        }

        // 按报名顺序排序
        Map<Long, VolunteerActivity> activityMap = activities.stream()
                .collect(Collectors.toMap(VolunteerActivity::getId, a -> a));

        // 创建者信息
        Set<Long> creatorIds = activities.stream()
                .map(VolunteerActivity::getCreatorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> creatorMap = creatorIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectBatchIds(creatorIds).stream()
                .filter(u -> u != null && u.getNickname() != null)
                .collect(Collectors.toMap(User::getId, User::getNickname));

        // 分类信息
        Set<Long> categoryIds = activities.stream()
                .map(VolunteerActivity::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        final Map<Long, String> categoryMap = categoryIds.isEmpty()
                ? Collections.emptyMap()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                .filter(c -> c != null && c.getName() != null)
                .collect(Collectors.toMap(Category::getId, Category::getName));

        // 报名人数统计
        final Map<Long, Long> signupCountMap = activityIds.isEmpty()
                ? Collections.emptyMap()
                : signupMapper.selectList(
                        new LambdaQueryWrapper<VolunteerSignup>()
                                .in(VolunteerSignup::getActivityId, activityIds)
                                .eq(VolunteerSignup::getStatus, 0)
                ).stream()
                .collect(Collectors.groupingBy(
                        VolunteerSignup::getActivityId,
                        Collectors.counting()
                ));

        // 按报名顺序返回
        return signups.stream()
                .map(signup -> activityMap.get(signup.getActivityId()))
                .filter(Objects::nonNull)
                .map(activity -> {
                    ActivityVO vo = new ActivityVO();
                    BeanUtils.copyProperties(activity, vo);
                    vo.setCreatorNickname(creatorMap.get(activity.getCreatorId()));
                    vo.setCategoryName(categoryMap.get(activity.getCategoryId()));
                    vo.setSignupCount(signupCountMap.getOrDefault(activity.getId(), 0L).intValue());
                    vo.setSignedUp(true);
                    return vo;
                })
                .collect(Collectors.toList());
    }
}
