// 支付记录业务实现
package com.canteen.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.Order;
import com.canteen.entity.PaymentRecord;
import com.canteen.mapper.OrderMapper;
import com.canteen.mapper.PaymentRecordMapper;
import com.canteen.service.OrderService;
import com.canteen.service.PaymentRecordService;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 支付记录业务实现
 */
@Service
public class PaymentRecordServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord> implements PaymentRecordService {

    private final OrderMapper orderMapper;
    private final OrderService orderService;

    // 构造器注入
    public PaymentRecordServiceImpl(OrderMapper orderMapper, OrderService orderService) {
        this.orderMapper = orderMapper;
        this.orderService = orderService;
    }

    @Override
    @Transactional
    public Result<PaymentRecord> createPaymentRecord(PaymentRecord paymentRecord) {
        // 设置默认值
        paymentRecord.setStatus(0); // 待支付
        paymentRecord.setCreatedAt(LocalDateTime.now());
        paymentRecord.setUpdatedAt(LocalDateTime.now());
        
        // 保存支付记录
        boolean saved = save(paymentRecord);
        if (saved) {
            return Result.success(paymentRecord);
        } else {
            return Result.error("创建支付记录失败");
        }
    }

    @Override
    public Result<PaymentRecord> getPaymentByOrderNo(String orderNo) {
        PaymentRecord paymentRecord = baseMapper.selectByOrderNo(orderNo);
        if (paymentRecord == null) {
            return Result.notFound("支付记录不存在");
        }
        return Result.success(paymentRecord);
    }

    @Override
    @Transactional
    public Result<Boolean> updatePaymentStatus(String orderNo, Integer status, String transactionId) {
        // 查询支付记录
        PaymentRecord paymentRecord = baseMapper.selectByOrderNo(orderNo);
        if (paymentRecord == null) {
            return Result.notFound("支付记录不存在");
        }
        
        // 更新支付记录
        paymentRecord.setStatus(status);
        paymentRecord.setTransactionId(transactionId);
        paymentRecord.setUpdatedAt(LocalDateTime.now());
        if (status == 1) { // 已支付
            paymentRecord.setPaymentTime(LocalDateTime.now());
        }
        
        boolean updated = updateById(paymentRecord);
        if (updated) {
            // 如果支付成功，更新订单状态
            if (status == 1) {
                Order order = orderMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Order>()
                        .eq("order_no", orderNo));
                if (order != null) {
                    orderService.updateOrderStatus(order.getId(), 2); // 订单状态改为已支付
                }
            }
            return Result.success(true);
        } else {
            return Result.error("更新支付状态失败");
        }
    }

    @Override
    @Transactional
    public Result<Boolean> handlePaymentCallback(String orderNo, String transactionId, Integer status, String callbackData) {
        // 查询支付记录
        PaymentRecord paymentRecord = baseMapper.selectByOrderNo(orderNo);
        if (paymentRecord == null) {
            return Result.notFound("支付记录不存在");
        }
        
        // 更新支付记录
        paymentRecord.setStatus(status);
        paymentRecord.setTransactionId(transactionId);
        paymentRecord.setCallbackData(callbackData);
        paymentRecord.setCallbackTime(LocalDateTime.now());
        paymentRecord.setUpdatedAt(LocalDateTime.now());
        if (status == 1) { // 已支付
            paymentRecord.setPaymentTime(LocalDateTime.now());
        }
        
        boolean updated = updateById(paymentRecord);
        if (updated) {
            // 如果支付成功，更新订单状态
            if (status == 1) {
                Order order = orderMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Order>()
                        .eq("order_no", orderNo));
                if (order != null) {
                    orderService.updateOrderStatus(order.getId(), 2); // 订单状态改为已支付
                }
            }
            return Result.success(true);
        } else {
            return Result.error("处理支付回调失败");
        }
    }
}