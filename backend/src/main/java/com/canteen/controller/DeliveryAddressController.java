// 配送地址相关接口
package com.canteen.controller;

import com.canteen.entity.DeliveryAddress;
import com.canteen.service.DeliveryAddressService;
import com.canteen.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 配送地址控制器
 * 接口前缀：/api/delivery-address
 */
@RestController
@RequestMapping("/delivery-address")
public class DeliveryAddressController {

    private final DeliveryAddressService deliveryAddressService;

    // 构造器注入
    public DeliveryAddressController(DeliveryAddressService deliveryAddressService) {
        this.deliveryAddressService = deliveryAddressService;
    }

    /**
     * 获取学生所有地址
     * GET /api/delivery-address/list/{studentId}
     */
    @GetMapping("/list/{studentId}")
    public Result<List<DeliveryAddress>> getAddressesByStudentId(@PathVariable Long studentId) {
        return deliveryAddressService.getAddressesByStudentId(studentId);
    }

    /**
     * 获取学生默认地址
     * GET /api/delivery-address/default/{studentId}
     */
    @GetMapping("/default/{studentId}")
    public Result<DeliveryAddress> getDefaultAddress(@PathVariable Long studentId) {
        return deliveryAddressService.getDefaultAddress(studentId);
    }

    /**
     * 添加地址
     * POST /api/delivery-address
     * 请求体：{"studentId": 1, "contactName": "张三", "contactPhone": "13800138001", "building": "1栋", "room": "101", "isDefault": 1}
     */
    @PostMapping
    public Result<DeliveryAddress> addAddress(@RequestBody DeliveryAddress address) {
        return deliveryAddressService.addAddress(address);
    }

    /**
     * 更新地址
     * PUT /api/delivery-address
     * 请求体：{"id": 1, "studentId": 1, "contactName": "张三", "contactPhone": "13800138001", "building": "1栋", "room": "102", "isDefault": 0}
     */
    @PutMapping
    public Result<DeliveryAddress> updateAddress(@RequestBody DeliveryAddress address) {
        return deliveryAddressService.updateAddress(address);
    }

    /**
     * 删除地址
     * DELETE /api/delivery-address/{addressId}/{studentId}
     */
    @DeleteMapping("/{addressId}/{studentId}")
    public Result<Void> deleteAddress(@PathVariable Long addressId, @PathVariable Long studentId) {
        return deliveryAddressService.deleteAddress(addressId, studentId);
    }

    /**
     * 设置默认地址
     * PUT /api/delivery-address/set-default/{addressId}/{studentId}
     */
    @PutMapping("/set-default/{addressId}/{studentId}")
    public Result<Void> setDefaultAddress(@PathVariable Long addressId, @PathVariable Long studentId) {
        return deliveryAddressService.setDefaultAddress(addressId, studentId);
    }
}