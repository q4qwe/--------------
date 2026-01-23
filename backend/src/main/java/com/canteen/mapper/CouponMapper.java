// 优惠券数据库操作
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.Coupon;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 优惠券Mapper
 */
@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {
    // 根据商家ID查询优惠券列表
    List<Coupon> selectByMerchantId(Long merchantId);
    
    // 查询可用优惠券列表
    List<Coupon> selectAvailableCoupons(Long userId);
    
    // 查询用户可领取的优惠券
    List<Coupon> selectAvailableToObtain(Long userId);
}