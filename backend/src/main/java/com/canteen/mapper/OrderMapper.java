// 订单数据库操作（扩展）
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 订单Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    // 分页查询学生订单
    IPage<Order> selectByStudentId(Page<Order> page, @Param("studentId") Long studentId);

    // 分页查询商家订单
    IPage<Order> selectByMerchantId(Page<Order> page, @Param("merchantId") Long merchantId, @Param("status") Integer status);

    // 分页查询配送员订单
    IPage<Order> selectByDeliveryPersonId(Page<Order> page, @Param("deliveryPersonId") Long deliveryPersonId);
}