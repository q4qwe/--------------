// 商品业务接口
package com.canteen.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.Product;
import com.canteen.util.Result;

public interface ProductService extends IService<Product> {
    // 分页查询商家商品
    Result<IPage<Product>> getProductByMerchantId(Long merchantId, Integer pageNum, Integer pageSize);

    // 分页查询热门商品
    Result<IPage<Product>> getHotProducts(Integer pageNum, Integer pageSize);

    // 分页查询分类商品
    Result<IPage<Product>> getProductByCategoryId(Long categoryId, Integer pageNum, Integer pageSize);

    // 根据ID查询商品
    Result<Product> getProductById(Long id);

    // 新增商品
    Result<Product> addProduct(Product product);

    // 修改商品
    Result<Product> updateProduct(Product product);

    // 上下架商品
    Result<Boolean> updateProductStatus(Long id, Integer status);
}
