// 商品相关接口
package com.canteen.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.canteen.entity.Product;
import com.canteen.service.ProductService;
import com.canteen.util.Result;
import org.springframework.web.bind.annotation.*;

/**
 * 商品接口控制器
 * 接口前缀：/product（最终路径：/api/product）
 */
@RestController
@RequestMapping("/product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 分页查询商家商品
     * GET /api/product/merchant/{merchantId}?pageNum=1&pageSize=10
     */
    @GetMapping("/merchant/{merchantId}")
    public Result<IPage<Product>> getProductByMerchantId(
            @PathVariable Long merchantId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return productService.getProductByMerchantId(merchantId, pageNum, pageSize);
    }

    /**
     * 分页查询热门商品
     * GET /api/product/hot?pageNum=1&pageSize=10
     */
    @GetMapping("/hot")
    public Result<IPage<Product>> getHotProducts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return productService.getHotProducts(pageNum, pageSize);
    }

    /**
     * 分页查询分类商品
     * GET /api/product/category/{categoryId}?pageNum=1&pageSize=10
     */
    @GetMapping("/category/{categoryId}")
    public Result<IPage<Product>> getProductByCategoryId(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return productService.getProductByCategoryId(categoryId, pageNum, pageSize);
    }

    /**
     * 根据ID查询商品
     * GET /api/product/{id}
     */
    @GetMapping("/{id}")
    public Result<Product> getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    /**
     * 新增商品
     * POST /api/product
     * 请求体：商品完整信息
     */
    @PostMapping
    public Result<Product> addProduct(@RequestBody Product product) {
        return productService.addProduct(product);
    }

    /**
     * 修改商品
     * PUT /api/product
     * 请求体：商品完整信息（含ID）
     */
    @PutMapping
    public Result<Product> updateProduct(@RequestBody Product product) {
        return productService.updateProduct(product);
    }

    /**
     * 上下架商品
     * PUT /api/product/status/{id}?status=0
     */
    @PutMapping("/status/{id}")
    public Result<Boolean> updateProductStatus(
            @PathVariable Long id,
            @RequestParam Integer status
    ) {
        return productService.updateProductStatus(id, status);
    }
}