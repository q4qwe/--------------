package com.canteen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.Order;
import com.canteen.entity.OrderItem;
import com.canteen.exception.BusinessException;
import com.canteen.mapper.OrderItemMapper;
import com.canteen.mapper.OrderMapper;
import com.canteen.service.OrderService;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 订单业务实现
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final OrderItemMapper orderItemMapper;

    public OrderServiceImpl(OrderItemMapper orderItemMapper) {
        this.orderItemMapper = orderItemMapper;
    }

    @Override
    @Transactional
    public Result<Order> createOrder(Order order, List<OrderItem> orderItems) {
        // 1. 校验参数
        if (order.getStudentId() == null || order.getMerchantId() == null) {
            return Result.badRequest("学生ID和商家ID不能为空");
        }
        if (orderItems == null || orderItems.isEmpty()) {
            return Result.badRequest("订单项不能为空");
        }
        // 2. 生成订单号
        String orderNo = LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 6);
        order.setOrderNo(orderNo);
        // 3. 默认状态：待支付（1）
        if (order.getOrderStatus() == null) {
            order.setOrderStatus(1);
        }
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        // 4. 保存订单
        boolean save = save(order);
        if (!save) {
            return Result.error("创建订单失败");
        }
        // 5. 保存订单项
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }
        // 6. 返回订单信息
        return Result.success(getById(order.getId()));
    }

    @Override
    public Result<IPage<Order>> getOrderByStudentId(Long studentId, Integer pageNum, Integer pageSize) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        IPage<Order> orderIPage = baseMapper.selectByStudentId(page, studentId);
        return Result.success(orderIPage);
    }

    @Override
    public Result<IPage<Order>> getOrderByMerchantId(Long merchantId, Integer status, Integer pageNum, Integer pageSize) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        IPage<Order> orderIPage = baseMapper.selectByMerchantId(page, merchantId, status);
        return Result.success(orderIPage);
    }

    @Override
    public Result<Order> getOrderById(Long id) {
        Order order = getById(id);
        if (order == null) {
            return Result.notFound("订单不存在");
        }
        // 查询订单项
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(id);
        // 可通过扩展VO返回订单项，这里简化处理
        return Result.success(order);
    }

    @Override
    public Result<Boolean> updateOrderStatus(Long id, Integer status) {
        Order order = getById(id);
        if (order == null) {
            return Result.notFound("订单不存在");
        }
        // 状态校验（示例：待支付→已支付，已支付→商家接单等）
        if (status == 8 && order.getOrderStatus() != 1) { // 取消订单只能是待支付状态
            return Result.badRequest("仅待支付订单可取消");
        }
        Order updateOrder = new Order();
        updateOrder.setId(id);
        updateOrder.setOrderStatus(status);
        updateOrder.setUpdatedAt(LocalDateTime.now());
        // 特殊状态处理
        if (status == 7) { // 完成
            updateOrder.setCompletedAt(LocalDateTime.now());
        } else if (status == 8) { // 取消
            updateOrder.setCancelledAt(LocalDateTime.now());
        } else if (status == 5) { // 配送中
            updateOrder.setDeliveryTimeActual(LocalDateTime.now());
        }
        boolean update = updateById(updateOrder);
        return Result.success(update);
    }

    @Override
    public Result<Boolean> cancelOrder(Long id, String reason) {
        Order order = getById(id);
        if (order == null) {
            return Result.notFound("订单不存在");
        }
        if (order.getOrderStatus() != 1) { // 仅待支付可取消
            return Result.badRequest("当前订单状态不支持取消");
        }
        Order updateOrder = new Order();
        updateOrder.setId(id);
        updateOrder.setOrderStatus(8); // 取消状态
        updateOrder.setCancelledAt(LocalDateTime.now());
        updateOrder.setCancelledReason(reason);
        updateOrder.setUpdatedAt(LocalDateTime.now());
        boolean update = updateById(updateOrder);
        return Result.success(update);
    }

    @Override
    public Result<Boolean> assignDeliveryPerson(Long orderId, Long deliveryPersonId) {
        Order order = getById(orderId);
        if (order == null) {
            return Result.notFound("订单不存在");
        }
        if (order.getOrderStatus() != 3) { // 仅商家已接单可分配配送员
            return Result.badRequest("当前订单状态不支持分配配送员");
        }
        Order updateOrder = new Order();
        updateOrder.setId(orderId);
        updateOrder.setDeliveryPersonId(deliveryPersonId);
        updateOrder.setOrderStatus(5); // 改为配送中
        updateOrder.setUpdatedAt(LocalDateTime.now());
        boolean update = updateById(updateOrder);
        return Result.success(update);
    }
}