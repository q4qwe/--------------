// 配送地址数据库操作
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.DeliveryAddress;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 配送地址Mapper
 */
@Mapper
public interface DeliveryAddressMapper extends BaseMapper<DeliveryAddress> {
    // 根据学生ID查询所有地址
    List<DeliveryAddress> selectByStudentId(Long studentId);
    
    // 查询学生默认地址
    DeliveryAddress selectDefaultByStudentId(Long studentId);
}