// 打卡记录业务接口
package com.canteen.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.CheckInRecord;
import com.canteen.util.Result;

import java.time.LocalDate;
import java.util.List;

/**
 * 打卡记录业务接口
 */
public interface CheckInRecordService extends IService<CheckInRecord> {
    // 用户打卡
    Result<CheckInRecord> checkIn(Long userId, Integer checkInType);
    
    // 查询用户今日是否已打卡
    Result<Boolean> isCheckedInToday(Long userId, Integer checkInType);
    
    // 查询用户打卡记录
    Result<List<CheckInRecord>> getUserCheckInRecords(Long userId, LocalDate startDate, LocalDate endDate);
    
    // 查询用户连续打卡天数
    Result<Integer> getConsecutiveCheckInDays(Long userId);
}