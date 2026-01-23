// 对账记录数据库操作
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.ReconciliationRecord;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

/**
 * 对账记录Mapper
 */
@Mapper
public interface ReconciliationRecordMapper extends BaseMapper<ReconciliationRecord> {
    // 根据对账日期查询对账记录
    ReconciliationRecord selectByDate(LocalDate reconciliationDate);
    
    // 查询对账记录列表
    List<ReconciliationRecord> selectReconciliationList(LocalDate startDate, LocalDate endDate, Integer status);
}