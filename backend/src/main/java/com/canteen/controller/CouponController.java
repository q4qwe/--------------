// 优惠券相关接口
package com.canteen.controller;

import com.canteen.annotation.RequiresPermission;
import com.canteen.entity.Coupon;
import com.canteen.service.CouponService;
import com.canteen.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 优惠券控制器
 * 接口前缀：/api/coupon
 */
@RestController
@RequestMapping("/coupon")
public class CouponController {

    private final CouponService couponService;

    // 构造器注入
    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    /**
     * 获取商家优惠券列表
     * GET /api/coupon/merchant/{merchantId}
     */
    @GetMapping("/merchant/{merchantId}")
    @RequiresPermission(userTypes = {2, 3}, requireLogin = true)
    public Result<List<Coupon>> getMerchantCoupons(@PathVariable Long merchantId) {
        return couponService.getMerchantCoupons(merchantId);
    }

    /**
     * 获取用户可用优惠券
     * GET /api/coupon/available/{userId}
     */
    @GetMapping("/available/{userId}")
    @RequiresPermission(userTypes = {1}, requireLogin = true)
    public Result<List<Coupon>> getUserAvailableCoupons(@PathVariable Long userId) {
        return couponService.getUserAvailableCoupons(userId);
    }

    /**
     * 获取用户可领取优惠券
     * GET /api/coupon/obtainable/{userId}
     */
    @GetMapping("/obtainable/{userId}")
    @RequiresPermission(userTypes = {1}, requireLogin = true)
    public Result<List<Coupon>> getAvailableToObtainCoupons(@PathVariable Long userId) {
        return couponService.getAvailableToObtainCoupons(userId);
    }

    /**
     * 领取优惠券
     * POST /api/coupon/obtain
     * 请求体：{"userId": 1, "couponId": 1}
     */
    @PostMapping("/obtain")
    @RequiresPermission(userTypes = {1}, requireLogin = true)
    public Result<Void> obtainCoupon(@RequestBody CouponObtainDTO dto) {
        return couponService.obtainCoupon(dto.getUserId(), dto.getCouponId());
    }

    /**
     * 创建优惠券
     * POST /api/coupon
     */
    @PostMapping
    @RequiresPermission(userTypes = {2, 3}, requireLogin = true)
    public Result<Coupon> createCoupon(@RequestBody Coupon coupon) {
        return couponService.createCoupon(coupon);
    }

    /**
     * 更新优惠券
     * PUT /api/coupon
     */
    @PutMapping
    @RequiresPermission(userTypes = {2, 3}, requireLogin = true)
    public Result<Coupon> updateCoupon(@RequestBody Coupon coupon) {
        return couponService.updateCoupon(coupon);
    }

    /**
     * 停用优惠券
     * PUT /api/coupon/disable/{couponId}
     */
    @PutMapping("/disable/{couponId}")
    @RequiresPermission(userTypes = {2, 3}, requireLogin = true)
    public Result<Void> disableCoupon(@PathVariable Long couponId) {
        return couponService.disableCoupon(couponId);
    }

    // 内部静态类，用于接收请求参数
    static class CouponObtainDTO {
        private Long userId;
        private Long couponId;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getCouponId() {
            return couponId;
        }

        public void setCouponId(Long couponId) {
            this.couponId = couponId;
        }
    }
}