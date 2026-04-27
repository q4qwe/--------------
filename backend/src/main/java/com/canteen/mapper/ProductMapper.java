// 商品数据库操作
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商品Mapper
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    // 分页查询商家的商品
    IPage<Product> selectByMerchantId(Page<Product> page, @Param("merchantId") Long merchantId);

    // 查询热门商品
    IPage<Product> selectHotProducts(Page<Product> page);

    // 分页查询分类商品
    IPage<Product> selectByCategoryId(Page<Product> page, @Param("categoryId") Long categoryId);
}