package com.canteen.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.CampusActivity;
import com.canteen.entity.ActivityParticipation;

import java.util.List;

/**
 * 校园活动服务接口
 */
public interface CampusActivityService extends IService<CampusActivity> {
    /**
     * 获取活动列表
     * @param category 活动分类
     * @param status 活动状态
     * @return 活动列表
     */
    List<CampusActivity> getActivityList(String category, String status);

    /**
     * 获取活动详情
     * @param id 活动ID
     * @return 活动详情
     */
    CampusActivity getActivityById(Long id);

    /**
     * 参与活动
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 参与结果
     */
    boolean joinActivity(Long activityId, Long userId);

    /**
     * 取消参与活动
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 取消结果
     */
    boolean cancelJoinActivity(Long activityId, Long userId);

    /**
     * 获取用户参与的活动列表
     * @param userId 用户ID
     * @return 参与活动列表
     */
    List<ActivityParticipation> getUserParticipations(Long userId);

    /**
     * 检查用户是否已参与活动
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 是否已参与
     */
    boolean checkUserJoined(Long activityId, Long userId);
}
