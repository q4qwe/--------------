// 配送地址业务接口
package com.canteen.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.DeliveryAddress;
import com.canteen.util.Result;

import java.util.List;

/**
 * 配送地址业务接口
 */
public interface DeliveryAddressService extends IService<DeliveryAddress> {
    // 获取学生所有地址
    Result<List<DeliveryAddress>> getAddressesByStudentId(Long studentId);
    
    // 获取学生默认地址
    Result<DeliveryAddress> getDefaultAddress(Long studentId);
    
    // 添加地址
    Result<DeliveryAddress> addAddress(DeliveryAddress address);
    
    // 更新地址
    Result<DeliveryAddress> updateAddress(DeliveryAddress address);
    
    // 删除地址
    Result<Void> deleteAddress(Long addressId, Long studentId);
    
    // 设置默认地址
    Result<Void> setDefaultAddress(Long addressId, Long studentId);
}