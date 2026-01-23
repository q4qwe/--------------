// 打卡记录业务实现
package com.canteen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.CheckInRecord;
import com.canteen.mapper.CheckInRecordMapper;
import com.canteen.service.CheckInRecordService;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 打卡记录业务实现
 */
@Service
public class CheckInRecordServiceImpl extends ServiceImpl<CheckInRecordMapper, CheckInRecord> implements CheckInRecordService {

    @Override
    @Transactional
    public Result<CheckInRecord> checkIn(Long userId, Integer checkInType) {
        // 1. 检查今日是否已打卡
        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<CheckInRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckInRecord::getUserId, userId)
               .eq(CheckInRecord::getCheckInDate, today)
               .eq(CheckInRecord::getCheckInType, checkInType);
        if (count(wrapper) > 0) {
            return Result.error("今日已打卡，请勿重复打卡");
        }
        
        // 2. 计算连续打卡天数
        int consecutiveDays = calculateConsecutiveDays(userId, checkInType);
        
        // 3. 计算获得的积分（连续打卡天数越多，积分越多）
        int pointsEarned = 10 + (consecutiveDays - 1) * 2;
        
        // 4. 创建打卡记录
        CheckInRecord checkInRecord = new CheckInRecord();
        checkInRecord.setUserId(userId);
        checkInRecord.setCheckInDate(today);
        checkInRecord.setCheckInTime(LocalDateTime.now());
        checkInRecord.setCheckInType(checkInType);
        checkInRecord.setPointsEarned(pointsEarned);
        checkInRecord.setStreakDays(consecutiveDays);
        checkInRecord.setCreatedAt(LocalDateTime.now());
        checkInRecord.setUpdatedAt(LocalDateTime.now());
        
        // 5. 保存打卡记录
        boolean saved = save(checkInRecord);
        if (saved) {
            return Result.success(checkInRecord);
        } else {
            return Result.error("打卡失败");
        }
    }

    @Override
    public Result<Boolean> isCheckedInToday(Long userId, Integer checkInType) {
        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<CheckInRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckInRecord::getUserId, userId)
               .eq(CheckInRecord::getCheckInDate, today)
               .eq(CheckInRecord::getCheckInType, checkInType);
        boolean isCheckedIn = count(wrapper) > 0;
        return Result.success(isCheckedIn);
    }

    @Override
    public Result<List<CheckInRecord>> getUserCheckInRecords(Long userId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<CheckInRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckInRecord::getUserId, userId)
               .between(CheckInRecord::getCheckInDate, startDate, endDate)
               .orderByDesc(CheckInRecord::getCheckInDate);
        List<CheckInRecord> records = list(wrapper);
        return Result.success(records);
    }

    @Override
    public Result<Integer> getConsecutiveCheckInDays(Long userId) {
        int consecutiveDays = calculateConsecutiveDays(userId, null);
        return Result.success(consecutiveDays);
    }

    /**
     * 计算连续打卡天数
     */
    private int calculateConsecutiveDays(Long userId, Integer checkInType) {
        LocalDate today = LocalDate.now();
        int consecutiveDays = 0;
        LocalDate currentDate = today;
        
        while (true) {
            LambdaQueryWrapper<CheckInRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CheckInRecord::getUserId, userId)
                   .eq(CheckInRecord::getCheckInDate, currentDate);
            
            if (checkInType != null) {
                wrapper.eq(CheckInRecord::getCheckInType, checkInType);
            }
            
            if (count(wrapper) > 0) {
                consecutiveDays++;
                currentDate = currentDate.minusDays(1);
            } else {
                break;
            }
        }
        
        return consecutiveDays;
    }
}