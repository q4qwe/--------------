// 配送业务接口
package com.canteen.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.DeliveryPerson;
import com.canteen.util.Result;

/**
 * 配送业务接口
 */
public interface DeliveryService extends IService<DeliveryPerson> {
    // 分页查询配送员
    Result<IPage<DeliveryPerson>> getDeliveryPersons(Integer pageNum, Integer pageSize);

    // 根据ID查询配送员
    Result<DeliveryPerson> getDeliveryPersonById(Long id);

    // 新增配送员
    Result<DeliveryPerson> addDeliveryPerson(DeliveryPerson deliveryPerson);

    // 更新配送员信息
    Result<Boolean> updateDeliveryPerson(DeliveryPerson deliveryPerson);

    // 删除配送员
    Result<Boolean> deleteDeliveryPerson(Long id);

    // 更新配送状态
    Result<Boolean> updateDeliveryStatus(Long orderId, Integer status);

    // 分页查询配送员的订单
    Result<IPage<?>> getDeliveryPersonOrders(Long deliveryPersonId, Integer pageNum, Integer pageSize);
}
