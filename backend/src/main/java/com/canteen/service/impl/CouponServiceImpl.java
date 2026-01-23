// 优惠券业务实现
package com.canteen.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.Coupon;
import com.canteen.entity.UserCoupon;
import com.canteen.mapper.CouponMapper;
import com.canteen.mapper.UserCouponMapper;
import com.canteen.service.CouponService;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠券业务实现
 */
@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {

    private final UserCouponMapper userCouponMapper;

    // 构造器注入
    public CouponServiceImpl(UserCouponMapper userCouponMapper) {
        this.userCouponMapper = userCouponMapper;
    }

    @Override
    public Result<List<Coupon>> getMerchantCoupons(Long merchantId) {
        List<Coupon> coupons = baseMapper.selectByMerchantId(merchantId);
        return Result.success(coupons);
    }

    @Override
    public Result<List<Coupon>> getUserAvailableCoupons(Long userId) {
        List<Coupon> coupons = baseMapper.selectAvailableCoupons(userId);
        return Result.success(coupons);
    }

    @Override
    public Result<List<Coupon>> getAvailableToObtainCoupons(Long userId) {
        List<Coupon> coupons = baseMapper.selectAvailableToObtain(userId);
        return Result.success(coupons);
    }

    @Override
    @Transactional
    public Result<Void> obtainCoupon(Long userId, Long couponId) {
        // 1. 查询优惠券是否存在
        Coupon coupon = getById(couponId);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }
        
        // 2. 检查优惠券是否可用
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            return Result.error("优惠券已过期或未开始");
        }
        if (coupon.getStatus() != 1) {
            return Result.error("优惠券不可用");
        }
        if (coupon.getRemainingCount() <= 0) {
            return Result.error("优惠券已领完");
        }
        
        // 3. 检查用户是否已达到领取限制
        Integer obtainedCount = userCouponMapper.selectObtainedCount(userId, couponId);
        if (obtainedCount >= coupon.getLimitPerUser()) {
            return Result.error("已达到领取上限");
        }
        
        // 4. 领取优惠券：扣减库存，添加用户优惠券记录
        coupon.setRemainingCount(coupon.getRemainingCount() - 1);
        updateById(coupon);
        
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setObtainTime(now);
        userCoupon.setStatus(0); // 未使用
        userCouponMapper.insert(userCoupon);
        
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Coupon> createCoupon(Coupon coupon) {
        // 设置初始值
        coupon.setRemainingCount(coupon.getTotalCount());
        coupon.setCreatedAt(LocalDateTime.now());
        coupon.setUpdatedAt(LocalDateTime.now());
        
        // 保存优惠券
        boolean saved = save(coupon);
        if (saved) {
            return Result.success(coupon);
        } else {
            return Result.error("创建优惠券失败");
        }
    }

    @Override
    @Transactional
    public Result<Coupon> updateCoupon(Coupon coupon) {
        coupon.setUpdatedAt(LocalDateTime.now());
        boolean updated = updateById(coupon);
        if (updated) {
            return Result.success(coupon);
        } else {
            return Result.error("更新优惠券失败");
        }
    }

    @Override
    @Transactional
    public Result<Void> disableCoupon(Long couponId) {
        Coupon coupon = getById(couponId);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }
        
        coupon.setStatus(3); // 已停用
        coupon.setUpdatedAt(LocalDateTime.now());
        boolean updated = updateById(coupon);
        if (updated) {
            return Result.success();
        } else {
            return Result.error("停用优惠券失败");
        }
    }
}