// 退款申请数据库操作
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.RefundApplication;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 退款申请Mapper
 */
@Mapper
public interface RefundApplicationMapper extends BaseMapper<RefundApplication> {
    // 根据订单ID查询退款申请
    RefundApplication selectByOrderId(Long orderId);
    
    // 根据商家ID查询退款申请列表
    List<RefundApplication> selectByMerchantId(Long merchantId, Integer status);
    
    // 根据用户ID查询退款申请列表
    List<RefundApplication> selectByUserId(Long userId, Integer status);
}