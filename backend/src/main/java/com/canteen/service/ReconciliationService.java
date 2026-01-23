// 对账业务接口
package com.canteen.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.ReconciliationRecord;
import com.canteen.util.Result;

import java.time.LocalDate;
import java.util.List;

/**
 * 对账业务接口
 */
public interface ReconciliationService extends IService<ReconciliationRecord> {
    // 执行对账
    Result<ReconciliationRecord> performReconciliation(LocalDate reconciliationDate);
    
    // 根据日期查询对账记录
    Result<ReconciliationRecord> getReconciliationByDate(LocalDate reconciliationDate);
    
    // 查询对账记录列表
    Result<List<ReconciliationRecord>> getReconciliationList(LocalDate startDate, LocalDate endDate, Integer status);
    
    // 手动确认对账结果
    Result<Boolean> confirmReconciliation(Long reconciliationId, Integer status, String remark);
}