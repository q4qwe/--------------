// 支付记录业务接口
package com.canteen.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.PaymentRecord;
import com.canteen.util.Result;

/**
 * 支付记录业务接口
 */
public interface PaymentRecordService extends IService<PaymentRecord> {
    // 创建支付记录
    Result<PaymentRecord> createPaymentRecord(PaymentRecord paymentRecord);
    
    // 根据订单号查询支付记录
    Result<PaymentRecord> getPaymentByOrderNo(String orderNo);
    
    // 更新支付状态
    Result<Boolean> updatePaymentStatus(String orderNo, Integer status, String transactionId);
    
    // 处理支付回调
    Result<Boolean> handlePaymentCallback(String orderNo, String transactionId, Integer status, String callbackData);
}