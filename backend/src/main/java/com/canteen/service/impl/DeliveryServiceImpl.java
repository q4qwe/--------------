// 配送业务实现
package com.canteen.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.DeliveryPerson;
import com.canteen.entity.Order;
import com.canteen.exception.BusinessException;
import com.canteen.mapper.DeliveryPersonMapper;
import com.canteen.mapper.OrderMapper;
import com.canteen.service.DeliveryService;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 配送业务实现
 */
@Service
public class DeliveryServiceImpl extends ServiceImpl<DeliveryPersonMapper, DeliveryPerson> implements DeliveryService {

    private final OrderMapper orderMapper;

    public DeliveryServiceImpl(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    @Override
    public Result<IPage<DeliveryPerson>> getDeliveryPersons(Integer pageNum, Integer pageSize) {
        Page<DeliveryPerson> page = new Page<>(pageNum, pageSize);
        IPage<DeliveryPerson> deliveryPersonIPage = baseMapper.selectPage(page, null);
        return Result.success(deliveryPersonIPage);
    }

    @Override
    public Result<DeliveryPerson> getDeliveryPersonById(Long id) {
        DeliveryPerson deliveryPerson = getById(id);
        if (deliveryPerson == null) {
            return Result.notFound("配送员不存在");
        }
        return Result.success(deliveryPerson);
    }

    @Override
    public Result<DeliveryPerson> addDeliveryPerson(DeliveryPerson deliveryPerson) {
        // 校验参数
        if (deliveryPerson.getName() == null || deliveryPerson.getPhone() == null) {
            return Result.badRequest("配送员姓名和手机号不能为空");
        }
        // 设置默认值
        if (deliveryPerson.getStatus() == null) {
            deliveryPerson.setStatus(1); // 默认为可用状态
        }
        deliveryPerson.setCreatedAt(LocalDateTime.now());
        deliveryPerson.setUpdatedAt(LocalDateTime.now());
        // 保存
        boolean save = save(deliveryPerson);
        if (!save) {
            return Result.error("新增配送员失败");
        }
        return Result.success(getById(deliveryPerson.getId()));
    }

    @Override
    public Result<Boolean> updateDeliveryPerson(DeliveryPerson deliveryPerson) {
        // 校验参数
        if (deliveryPerson.getId() == null) {
            return Result.badRequest("配送员ID不能为空");
        }
        // 检查是否存在
        if (getById(deliveryPerson.getId()) == null) {
            return Result.notFound("配送员不存在");
        }
        // 更新
        deliveryPerson.setUpdatedAt(LocalDateTime.now());
        boolean update = updateById(deliveryPerson);
        return Result.success(update);
    }

    @Override
    public Result<Boolean> deleteDeliveryPerson(Long id) {
        // 检查是否存在
        if (getById(id) == null) {
            return Result.notFound("配送员不存在");
        }
        // 删除
        boolean remove = removeById(id);
        return Result.success(remove);
    }

    @Override
    public Result<Boolean> updateDeliveryStatus(Long orderId, Integer status) {
        // 检查订单是否存在
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return Result.notFound("订单不存在");
        }
        // 校验状态
        if (status != 5 && status != 6) {
            return Result.badRequest("无效的配送状态");
        }
        // 状态流转校验
        if (status == 5 && order.getOrderStatus() != 4) {
            return Result.badRequest("仅商家已接单的订单可开始配送");
        }
        if (status == 6 && order.getOrderStatus() != 5) {
            return Result.badRequest("仅配送中的订单可标记为已送达");
        }
        // 更新订单状态
        Order updateOrder = new Order();
        updateOrder.setId(orderId);
        updateOrder.setOrderStatus(status);
        updateOrder.setUpdatedAt(LocalDateTime.now());
        if (status == 5) {
            // 开始配送
            updateOrder.setDeliveryTimeActual(LocalDateTime.now());
        } else if (status == 6) {
            // 已送达
            updateOrder.setCompletedAt(LocalDateTime.now());
        }
        int update = orderMapper.updateById(updateOrder);
        return Result.success(update > 0);
    }

    @Override
    public Result<IPage<?>> getDeliveryPersonOrders(Long deliveryPersonId, Integer pageNum, Integer pageSize) {
        // 检查配送员是否存在
        if (getById(deliveryPersonId) == null) {
            return Result.notFound("配送员不存在");
        }
        // 查询配送员的订单
        Page<Order> page = new Page<>(pageNum, pageSize);
        IPage<Order> orderIPage = orderMapper.selectByDeliveryPersonId(page, deliveryPersonId);
        return Result.success(orderIPage);
    }
}
