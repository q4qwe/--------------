// 用户优惠券关联数据库操作
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户优惠券关联Mapper
 */
@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {
    // 根据用户ID查询优惠券列表
    List<UserCoupon> selectByUserId(Long userId);
    
    // 根据用户ID和状态查询优惠券
    List<UserCoupon> selectByUserIdAndStatus(Long userId, Integer status);
    
    // 查询用户已领取的优惠券数量
    Integer selectObtainedCount(Long userId, Long couponId);
}