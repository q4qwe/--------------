// 退款申请业务实现
package com.canteen.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.Order;
import com.canteen.entity.RefundApplication;
import com.canteen.mapper.OrderMapper;
import com.canteen.mapper.RefundApplicationMapper;
import com.canteen.service.OrderService;
import com.canteen.service.RefundApplicationService;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 退款申请业务实现
 */
@Service
public class RefundApplicationServiceImpl extends ServiceImpl<RefundApplicationMapper, RefundApplication> implements RefundApplicationService {

    private final OrderMapper orderMapper;
    private final OrderService orderService;

    // 构造器注入
    public RefundApplicationServiceImpl(OrderMapper orderMapper, OrderService orderService) {
        this.orderMapper = orderMapper;
        this.orderService = orderService;
    }

    @Override
    @Transactional
    public Result<RefundApplication> createRefundApplication(RefundApplication refundApplication) {
        // 1. 验证订单是否存在
        Order order = orderMapper.selectById(refundApplication.getOrderId());
        if (order == null) {
            return Result.error("订单不存在");
        }
        
        // 2. 设置默认值
        refundApplication.setOrderNo(order.getOrderNo());
        refundApplication.setMerchantId(order.getMerchantId());
        refundApplication.setStatus(0); // 待处理
        refundApplication.setApplyTime(LocalDateTime.now());
        refundApplication.setCreatedAt(LocalDateTime.now());
        refundApplication.setUpdatedAt(LocalDateTime.now());
        
        // 3. 生成退款单号
        String refundNo = "REF" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 6);
        refundApplication.setRefundNo(refundNo);
        
        // 4. 保存退款申请
        boolean saved = save(refundApplication);
        if (saved) {
            // 5. 更新订单状态为待退款
            orderService.updateOrderStatus(order.getId(), 10); // 新增状态：待退款
            return Result.success(refundApplication);
        } else {
            return Result.error("创建退款申请失败");
        }
    }

    @Override
    public Result<RefundApplication> getRefundByOrderId(Long orderId) {
        RefundApplication refundApplication = baseMapper.selectByOrderId(orderId);
        if (refundApplication == null) {
            return Result.notFound("退款申请不存在");
        }
        return Result.success(refundApplication);
    }

    @Override
    public Result<List<RefundApplication>> getRefundsByMerchantId(Long merchantId, Integer status) {
        List<RefundApplication> refundApplications = baseMapper.selectByMerchantId(merchantId, status);
        return Result.success(refundApplications);
    }

    @Override
    public Result<List<RefundApplication>> getRefundsByUserId(Long userId, Integer status) {
        List<RefundApplication> refundApplications = baseMapper.selectByUserId(userId, status);
        return Result.success(refundApplications);
    }

    @Override
    @Transactional
    public Result<Boolean> handleRefundApplication(Long refundId, Integer status, String rejectionReason, Long handlerId) {
        // 1. 查询退款申请
        RefundApplication refundApplication = getById(refundId);
        if (refundApplication == null) {
            return Result.notFound("退款申请不存在");
        }
        
        // 2. 更新退款申请状态
        refundApplication.setStatus(status);
        refundApplication.setHandleTime(LocalDateTime.now());
        refundApplication.setHandlerId(handlerId);
        refundApplication.setUpdatedAt(LocalDateTime.now());
        
        if (status == 2) { // 已拒绝
            refundApplication.setRejectionReason(rejectionReason);
        }
        
        boolean updated = updateById(refundApplication);
        if (updated) {
            // 3. 更新订单状态
            Order order = orderMapper.selectById(refundApplication.getOrderId());
            if (order != null) {
                if (status == 1) { // 已同意，订单状态改为退款中
                    orderService.updateOrderStatus(order.getId(), 11); // 新增状态：退款中
                } else if (status == 2) { // 已拒绝，订单状态恢复为已完成
                    orderService.updateOrderStatus(order.getId(), 7); // 已完成
                }
            }
            return Result.success(true);
        } else {
            return Result.error("处理退款申请失败");
        }
    }

    @Override
    @Transactional
    public Result<Boolean> completeRefund(Long refundId, String transactionId) {
        // 1. 查询退款申请
        RefundApplication refundApplication = getById(refundId);
        if (refundApplication == null) {
            return Result.notFound("退款申请不存在");
        }
        
        // 2. 更新退款申请状态
        refundApplication.setStatus(3); // 已退款
        refundApplication.setTransactionId(transactionId);
        refundApplication.setRefundTime(LocalDateTime.now());
        refundApplication.setUpdatedAt(LocalDateTime.now());
        
        boolean updated = updateById(refundApplication);
        if (updated) {
            // 3. 更新订单状态
            Order order = orderMapper.selectById(refundApplication.getOrderId());
            if (order != null) {
                orderService.updateOrderStatus(order.getId(), 9); // 已退款
            }
            return Result.success(true);
        } else {
            return Result.error("完成退款失败");
        }
    }
}