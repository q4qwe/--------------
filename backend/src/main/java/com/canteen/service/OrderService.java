// 订单业务接口（扩展）
package com.canteen.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.Order;
import com.canteen.entity.OrderItem;
import com.canteen.util.Result;

import java.util.List;

/**
 * 订单业务接口
 */
public interface OrderService extends IService<Order> {
    // 创建订单（含订单项）
    Result<Order> createOrder(Order order, List<OrderItem> orderItems);

    // 分页查询学生订单
    Result<IPage<Order>> getOrderByStudentId(Long studentId, Integer pageNum, Integer pageSize);

    // 分页查询商家订单
    Result<IPage<Order>> getOrderByMerchantId(Long merchantId, Integer status, Integer pageNum, Integer pageSize);

    // 根据ID查询订单（含订单项）
    Result<Order> getOrderById(Long id);

    // 修改订单状态
    Result<Boolean> updateOrderStatus(Long id, Integer status);

    // 取消订单
    Result<Boolean> cancelOrder(Long id, String reason);

    // 分配配送员
    Result<Boolean> assignDeliveryPerson(Long orderId, Long deliveryPersonId);
}