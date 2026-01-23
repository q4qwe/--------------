//商家信息Mapper
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.MerchantInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商家信息Mapper
 */
@Mapper
public interface MerchantInfoMapper extends BaseMapper<MerchantInfo> {
    // 基础CRUD由BaseMapper提供
}