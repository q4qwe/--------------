//商品排行榜Mapper
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.ProductRanking;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品排行榜Mapper
 */
@Mapper
public interface ProductRankingMapper extends BaseMapper<ProductRanking> {
}
