// 打卡相关接口
package com.canteen.controller;

import com.canteen.annotation.RequiresPermission;
import com.canteen.entity.CheckInRecord;
import com.canteen.service.CheckInRecordService;
import com.canteen.util.Result;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 打卡控制器
 * 接口前缀：/api/check-in
 */
@RestController
@RequestMapping("/check-in")
public class CheckInController {

    private final CheckInRecordService checkInRecordService;

    // 构造器注入
    public CheckInController(CheckInRecordService checkInRecordService) {
        this.checkInRecordService = checkInRecordService;
    }

    /**
     * 用户打卡
     * POST /api/check-in
     * 请求体：{"userId": 1, "checkInType": 1}
     */
    @PostMapping
    @RequiresPermission(userTypes = {1}, requireLogin = true)
    public Result<CheckInRecord> checkIn(@RequestBody CheckInDTO checkInDTO) {
        return checkInRecordService.checkIn(checkInDTO.getUserId(), checkInDTO.getCheckInType());
    }

    /**
     * 查询用户今日是否已打卡
     * GET /api/check-in/today/{userId}?checkInType=1
     */
    @GetMapping("/today/{userId}")
    @RequiresPermission(userTypes = {1}, requireLogin = true)
    public Result<Boolean> isCheckedInToday(@PathVariable Long userId, @RequestParam Integer checkInType) {
        return checkInRecordService.isCheckedInToday(userId, checkInType);
    }

    /**
     * 查询用户打卡记录
     * GET /api/check-in/records/{userId}?startDate=2024-01-01&endDate=2024-01-31
     */
    @GetMapping("/records/{userId}")
    @RequiresPermission(userTypes = {1}, requireLogin = true)
    public Result<List<CheckInRecord>> getUserCheckInRecords(
            @PathVariable Long userId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return checkInRecordService.getUserCheckInRecords(userId, startDate, endDate);
    }

    /**
     * 查询用户连续打卡天数
     * GET /api/check-in/consecutive/{userId}
     */
    @GetMapping("/consecutive/{userId}")
    @RequiresPermission(userTypes = {1}, requireLogin = true)
    public Result<Integer> getConsecutiveCheckInDays(@PathVariable Long userId) {
        return checkInRecordService.getConsecutiveCheckInDays(userId);
    }

    // 内部静态类，用于接收请求参数
    static class CheckInDTO {
        private Long userId;
        private Integer checkInType;

        // Getters and Setters
        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Integer getCheckInType() {
            return checkInType;
        }

        public void setCheckInType(Integer checkInType) {
            this.checkInType = checkInType;
        }
    }
}