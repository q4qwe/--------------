package com.canteen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.CampusActivity;
import com.canteen.entity.ActivityParticipation;
import com.canteen.mapper.CampusActivityMapper;
import com.canteen.mapper.ActivityParticipationMapper;
import com.canteen.service.CampusActivityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 校园活动服务实现类
 */
@Service
public class CampusActivityServiceImpl extends ServiceImpl<CampusActivityMapper, CampusActivity> implements CampusActivityService {

    @Resource
    private ActivityParticipationMapper activityParticipationMapper;

    @Override
    public List<CampusActivity> getActivityList(String category, String status) {
        QueryWrapper<CampusActivity> queryWrapper = new QueryWrapper<>();

        if (status != null && !status.equals("all")) {
            if ("ongoing".equals(status)) {
                queryWrapper.eq("status", 1);
            } else if ("upcoming".equals(status)) {
                queryWrapper.eq("status", 2);
            } else if ("ended".equals(status)) {
                queryWrapper.eq("status", 0);
            }
        }

        queryWrapper.orderByDesc("created_at");
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public CampusActivity getActivityById(Long id) {
        QueryWrapper<CampusActivity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", id);
        return baseMapper.selectOne(queryWrapper);
    }

    private Map<String, Object> convertToFrontendFormat(CampusActivity activity) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", activity.getId());
        map.put("title", activity.getTitle());
        map.put("description", activity.getDescription());
        map.put("imageUrl", activity.getCoverImage());
        map.put("status", convertStatus(activity.getStatus()));
        map.put("startTime", activity.getStartTime());
        map.put("endTime", activity.getEndTime());
        map.put("location", activity.getLocation());
        map.put("participantCount", activity.getCurrentParticipants());
        map.put("createTime", activity.getCreatedAt());
        map.put("detail", activity.getDescription());
        map.put("rules", "1. 按时参加活动\n2. 遵守活动规则\n3. 保持场地卫生");
        map.put("category", activity.getActivityType());
        return map;
    }

    private String convertStatus(Integer status) {
        if (status == null) return "ended";
        switch (status) {
            case 1: return "ongoing";
            case 2: return "upcoming";
            default: return "ended";
        }
    }

    @Transactional
    @Override
    public boolean joinActivity(Long activityId, Long userId) {
        // 检查活动是否存在
        CampusActivity activity = getActivityById(activityId);
        if (activity == null) {
            return false;
        }

        // 检查活动状态
        if (activity.getStatus() != 1) {
            return false;
        }

        // 检查用户是否已参与
        QueryWrapper<ActivityParticipation> participationWrapper = new QueryWrapper<>();
        participationWrapper.eq("activity_id", activityId);
        participationWrapper.eq("student_id", userId);
        if (activityParticipationMapper.selectCount(participationWrapper) > 0) {
            return false;
        }

        // 创建参与记录
        ActivityParticipation participation = new ActivityParticipation();
        participation.setActivityId(activityId);
        participation.setStudentId(userId);

        if (activityParticipationMapper.insert(participation) <= 0) {
            return false;
        }

        // 更新活动参与人数
        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        baseMapper.updateById(activity);

        return true;
    }

    @Transactional
    @Override
    public boolean cancelJoinActivity(Long activityId, Long userId) {
        // 检查参与记录
        QueryWrapper<ActivityParticipation> participationWrapper = new QueryWrapper<>();
        participationWrapper.eq("activity_id", activityId);
        participationWrapper.eq("student_id", userId);

        ActivityParticipation participation = activityParticipationMapper.selectOne(participationWrapper);
        if (participation == null) {
            return false;
        }

        // 删除参与记录
        if (activityParticipationMapper.deleteById(participation.getId()) <= 0) {
            return false;
        }

        // 更新活动参与人数
        CampusActivity activity = getActivityById(activityId);
        if (activity != null && activity.getCurrentParticipants() > 0) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            baseMapper.updateById(activity);
        }

        return true;
    }

    @Override
    public List<ActivityParticipation> getUserParticipations(Long userId) {
        QueryWrapper<ActivityParticipation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", userId);
        queryWrapper.orderByDesc("joined_at");
        return activityParticipationMapper.selectList(queryWrapper);
    }

    @Override
    public boolean checkUserJoined(Long activityId, Long userId) {
        QueryWrapper<ActivityParticipation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId);
        queryWrapper.eq("student_id", userId);
        return activityParticipationMapper.selectCount(queryWrapper) > 0;
    }
}
