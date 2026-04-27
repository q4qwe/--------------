// 分类服务实现
package com.canteen.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.Category;
import com.canteen.mapper.CategoryMapper;
import com.canteen.service.CategoryService;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类服务实现
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    /**
     * 获取所有分类
     * @return 分类列表
     */
    @Override
    public Result<List<Category>> getAllCategories() {
        try {
            List<Category> categories = baseMapper.selectList(null);
            return Result.success(categories);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取分类列表失败");
        }
    }

    /**
     * 根据ID获取分类
     * @param id 分类ID
     * @return 分类信息
     */
    @Override
    public Result<Category> getCategoryById(Long id) {
        try {
            Category category = baseMapper.selectById(id);
            if (category == null) {
                return Result.error("分类不存在");
            }
            return Result.success(category);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取分类信息失败");
        }
    }
}