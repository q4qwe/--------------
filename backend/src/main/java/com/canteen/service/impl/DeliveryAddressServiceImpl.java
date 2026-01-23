// 配送地址业务实现
package com.canteen.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.DeliveryAddress;
import com.canteen.mapper.DeliveryAddressMapper;
import com.canteen.service.DeliveryAddressService;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 配送地址业务实现
 */
@Service
public class DeliveryAddressServiceImpl extends ServiceImpl<DeliveryAddressMapper, DeliveryAddress> implements DeliveryAddressService {

    @Override
    public Result<List<DeliveryAddress>> getAddressesByStudentId(Long studentId) {
        List<DeliveryAddress> addresses = baseMapper.selectByStudentId(studentId);
        return Result.success(addresses);
    }

    @Override
    public Result<DeliveryAddress> getDefaultAddress(Long studentId) {
        DeliveryAddress defaultAddress = baseMapper.selectDefaultByStudentId(studentId);
        return Result.success(defaultAddress);
    }

    @Override
    @Transactional
    public Result<DeliveryAddress> addAddress(DeliveryAddress address) {
        // 如果设置为默认地址，先将其他地址设为非默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            resetDefaultAddress(address.getStudentId());
        }
        // 保存新地址
        boolean saved = save(address);
        if (saved) {
            return Result.success(address);
        } else {
            return Result.error("添加地址失败");
        }
    }

    @Override
    @Transactional
    public Result<DeliveryAddress> updateAddress(DeliveryAddress address) {
        // 验证地址是否存在且属于该学生
        DeliveryAddress existingAddress = getById(address.getId());
        if (existingAddress == null) {
            return Result.error("地址不存在");
        }
        if (!existingAddress.getStudentId().equals(address.getStudentId())) {
            return Result.error("无权修改该地址");
        }
        // 如果设置为默认地址，先将其他地址设为非默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            resetDefaultAddress(address.getStudentId());
        }
        // 更新地址
        boolean updated = updateById(address);
        if (updated) {
            return Result.success(address);
        } else {
            return Result.error("更新地址失败");
        }
    }

    @Override
    @Transactional
    public Result<Void> deleteAddress(Long addressId, Long studentId) {
        // 验证地址是否存在且属于该学生
        DeliveryAddress address = getById(addressId);
        if (address == null) {
            return Result.error("地址不存在");
        }
        if (!address.getStudentId().equals(studentId)) {
            return Result.error("无权删除该地址");
        }
        // 删除地址
        boolean deleted = removeById(addressId);
        if (deleted) {
            return Result.success();
        } else {
            return Result.error("删除地址失败");
        }
    }

    @Override
    @Transactional
    public Result<Void> setDefaultAddress(Long addressId, Long studentId) {
        // 验证地址是否存在且属于该学生
        DeliveryAddress address = getById(addressId);
        if (address == null) {
            return Result.error("地址不存在");
        }
        if (!address.getStudentId().equals(studentId)) {
            return Result.error("无权操作该地址");
        }
        // 先将所有地址设为非默认
        resetDefaultAddress(studentId);
        // 将当前地址设为默认
        address.setIsDefault(1);
        boolean updated = updateById(address);
        if (updated) {
            return Result.success();
        } else {
            return Result.error("设置默认地址失败");
        }
    }

    /**
     * 重置学生的默认地址（将所有地址设为非默认）
     */
    private void resetDefaultAddress(Long studentId) {
        baseMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<DeliveryAddress>()
                .eq("student_id", studentId)
                .set("is_default", 0));
    }
}