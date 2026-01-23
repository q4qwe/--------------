// 退款申请业务接口
package com.canteen.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.RefundApplication;
import com.canteen.util.Result;

import java.util.List;

/**
 * 退款申请业务接口
 */
public interface RefundApplicationService extends IService<RefundApplication> {
    // 创建退款申请
    Result<RefundApplication> createRefundApplication(RefundApplication refundApplication);
    
    // 根据订单ID查询退款申请
    Result<RefundApplication> getRefundByOrderId(Long orderId);
    
    // 根据商家ID查询退款申请列表
    Result<List<RefundApplication>> getRefundsByMerchantId(Long merchantId, Integer status);
    
    // 根据用户ID查询退款申请列表
    Result<List<RefundApplication>> getRefundsByUserId(Long userId, Integer status);
    
    // 处理退款申请
    Result<Boolean> handleRefundApplication(Long refundId, Integer status, String rejectionReason, Long handlerId);
    
    // 完成退款
    Result<Boolean> completeRefund(Long refundId, String transactionId);
}