// 优惠券业务接口
package com.canteen.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.Coupon;
import com.canteen.util.Result;

import java.util.List;

/**
 * 优惠券业务接口
 */
public interface CouponService extends IService<Coupon> {
    // 获取商家优惠券列表
    Result<List<Coupon>> getMerchantCoupons(Long merchantId);
    
    // 获取用户可用优惠券
    Result<List<Coupon>> getUserAvailableCoupons(Long userId);
    
    // 获取用户可领取优惠券
    Result<List<Coupon>> getAvailableToObtainCoupons(Long userId);
    
    // 领取优惠券
    Result<Void> obtainCoupon(Long userId, Long couponId);
    
    // 创建优惠券
    Result<Coupon> createCoupon(Coupon coupon);
    
    // 更新优惠券
    Result<Coupon> updateCoupon(Coupon coupon);
    
    // 停用优惠券
    Result<Void> disableCoupon(Long couponId);
}