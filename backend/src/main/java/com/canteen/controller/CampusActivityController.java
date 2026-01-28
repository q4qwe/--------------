package com.canteen.controller;

import com.canteen.entity.CampusActivity;
import com.canteen.entity.ActivityParticipation;
import com.canteen.service.CampusActivityService;
import com.canteen.util.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 校园活动控制器
 */
@RestController
@RequestMapping("/activity")
@Api(tags = "校园活动管理")
public class CampusActivityController {

    @Resource
    private CampusActivityService campusActivityService;

    /**
     * 获取活动列表
     * @param category 活动分类
     * @param status 活动状态
     * @return 活动列表
     */
    @GetMapping("/list")
    @ApiOperation("获取活动列表")
    public Result<List<Map<String, Object>>> getActivityList(
            @RequestParam(value = "category", defaultValue = "all") String category,
            @RequestParam(value = "status", defaultValue = "all") String status) {
        List<CampusActivity> activities = campusActivityService.getActivityList(category, status);
        return Result.success(convertToFrontendList(activities));
    }

    /**
     * 获取活动详情
     * @param id 活动ID
     * @return 活动详情
     */
    @GetMapping("/detail/{id}")
    @ApiOperation("获取活动详情")
    public Result<Map<String, Object>> getActivityDetail(@PathVariable Long id) {
        CampusActivity activity = campusActivityService.getActivityById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        return Result.success(convertToFrontendFormat(activity));
    }

    private List<Map<String, Object>> convertToFrontendList(List<CampusActivity> activities) {
        java.util.function.Function<CampusActivity, Map<String, Object>> converter = this::convertToFrontendFormat;
        return activities.stream().map(converter).collect(java.util.stream.Collectors.toList());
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

    /**
     * 参与活动
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 参与结果
     */
    @PostMapping("/join")
    @ApiOperation("参与活动")
    public Result<Boolean> joinActivity(
            @RequestParam Long activityId,
            @RequestParam Long userId) {
        boolean result = campusActivityService.joinActivity(activityId, userId);
        if (result) {
            return Result.success(true);
        } else {
            return Result.error("参与失败");
        }
    }

    /**
     * 取消参与活动
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 取消结果
     */
    @PostMapping("/cancel-join")
    @ApiOperation("取消参与活动")
    public Result<Boolean> cancelJoinActivity(
            @RequestParam Long activityId,
            @RequestParam Long userId) {
        boolean result = campusActivityService.cancelJoinActivity(activityId, userId);
        if (result) {
            return Result.success(true);
        } else {
            return Result.error("取消参与失败");
        }
    }

    /**
     * 获取用户参与的活动列表
     * @param userId 用户ID
     * @return 参与活动列表
     */
    @GetMapping("/user-participations")
    @ApiOperation("获取用户参与的活动列表")
    public Result<List<ActivityParticipation>> getUserParticipations(@RequestParam Long userId) {
        List<ActivityParticipation> participations = campusActivityService.getUserParticipations(userId);
        return Result.success(participations);
    }

    /**
     * 检查用户是否已参与活动
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 是否已参与
     */
    @GetMapping("/check-joined")
    @ApiOperation("检查用户是否已参与活动")
    public Result<Boolean> checkUserJoined(
            @RequestParam Long activityId,
            @RequestParam Long userId) {
        boolean joined = campusActivityService.checkUserJoined(activityId, userId);
        return Result.success(joined);
    }
}
