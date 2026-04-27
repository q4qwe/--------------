package com.canteen.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.Product;
import com.canteen.mapper.ProductMapper;
import com.canteen.service.ProductService;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public Result<IPage<Product>> getProductByMerchantId(Long merchantId, Integer pageNum, Integer pageSize) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        IPage<Product> productIPage = baseMapper.selectByMerchantId(page, merchantId);
        return Result.success(productIPage);
    }

    @Override
    public Result<IPage<Product>> getHotProducts(Integer pageNum, Integer pageSize) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        IPage<Product> productIPage = baseMapper.selectHotProducts(page);
        return Result.success(productIPage);
    }

    @Override
    public Result<IPage<Product>> getProductByCategoryId(Long categoryId, Integer pageNum, Integer pageSize) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        IPage<Product> productIPage = baseMapper.selectByCategoryId(page, categoryId);
        return Result.success(productIPage);
    }

    @Override
    public Result<Product> getProductById(Long id) {
        Product product = getById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }

    @Override
    public Result<Product> addProduct(Product product) {
        boolean save = save(product);
        if (save) {
            return Result.success(product);
        } else {
            return Result.error("新增商品失败");
        }
    }

    @Override
    public Result<Product> updateProduct(Product product) {
        boolean update = updateById(product);
        if (update) {
            return Result.success(product);
        } else {
            return Result.error("修改商品失败");
        }
    }

    @Override
    public Result<Boolean> updateProductStatus(Long id, Integer status) {
        Product product = new Product();
        product.setId(id);
        product.setStatus(status);
        boolean update = updateById(product);
        if (update) {
            return Result.success(true);
        } else {
            return Result.error("修改商品状态失败");
        }
    }
}