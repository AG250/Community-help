package com.xxx.community.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xxx.community.module.activity.entity.VolunteerActivity;
import com.xxx.community.module.activity.mapper.VolunteerActivityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ActivityStatusScheduler {

    private final VolunteerActivityMapper activityMapper;

    /**
     * 每分钟执行一次，自动更新志愿活动状态
     * 0: 可报名(未开始) -> 当前时间 < startTime
     * 1: 进行中 -> startTime <= 当前时间 < endTime
     * 2: 已结束 -> 当前时间 >= endTime
     */
    @Scheduled(fixedRate = 600000) // 每10分钟执行一次
    public void updateActivityStatus() {
        LocalDateTime now = LocalDateTime.now();

        // 1. 查找所有未开始(status=0)但已到开始时间的活动，更新为进行中(status=1)
        LambdaQueryWrapper<VolunteerActivity> startWrapper = new LambdaQueryWrapper<>();
        startWrapper.eq(VolunteerActivity::getStatus, 0)
                .le(VolunteerActivity::getStartTime, now)
                .gt(VolunteerActivity::getEndTime, now);

        List<VolunteerActivity> startedActivities = activityMapper.selectList(startWrapper);
        if (!startedActivities.isEmpty()) {
            for (VolunteerActivity activity : startedActivities) {
                activity.setStatus(1);
                activityMapper.updateById(activity);
                log.info("活动 [{}] 状态更新为：进行中", activity.getTitle());
            }
        }

        // 2. 查找所有进行中(status=1)但已到结束时间的活动，更新为已结束(status=2)
        LambdaQueryWrapper<VolunteerActivity> endWrapper = new LambdaQueryWrapper<>();
        endWrapper.eq(VolunteerActivity::getStatus, 1)
                .le(VolunteerActivity::getEndTime, now);

        List<VolunteerActivity> endedActivities = activityMapper.selectList(endWrapper);
        if (!endedActivities.isEmpty()) {
            for (VolunteerActivity activity : endedActivities) {
                activity.setStatus(2);
                activityMapper.updateById(activity);
                log.info("活动 [{}] 状态更新为：已结束", activity.getTitle());
            }
        }

        // 3. 查找所有未开始(status=0)但已到结束时间的活动（未开始直接跳到已结束的情况），更新为已结束(status=2)
        LambdaQueryWrapper<VolunteerActivity> skipWrapper = new LambdaQueryWrapper<>();
        skipWrapper.eq(VolunteerActivity::getStatus, 0)
                .le(VolunteerActivity::getEndTime, now);

        List<VolunteerActivity> skippedActivities = activityMapper.selectList(skipWrapper);
        if (!skippedActivities.isEmpty()) {
            for (VolunteerActivity activity : skippedActivities) {
                activity.setStatus(2);
                activityMapper.updateById(activity);
                log.info("活动 [{}] 状态更新为：已结束(未开始直接结束)", activity.getTitle());
            }
        }
    }
}
