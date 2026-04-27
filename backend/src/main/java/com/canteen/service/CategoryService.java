// 分类服务接口
package com.canteen.service;

import com.canteen.entity.Category;
import com.canteen.util.Result;

import java.util.List;

/**
 * 分类服务接口
 */
public interface CategoryService {

    /**
     * 获取所有分类
     * @return 分类列表
     */
    Result<List<Category>> getAllCategories();

    /**
     * 根据ID获取分类
     * @param id 分类ID
     * @return 分类信息
     */
    Result<Category> getCategoryById(Long id);
}
