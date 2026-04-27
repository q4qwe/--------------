// 管理员相关接口
package com.canteen.controller;

import com.canteen.annotation.RequiresPermission;
import com.canteen.entity.*;
import com.canteen.service.*;
import com.canteen.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员接口控制器
 * 接口前缀：/admin（最终路径：/api/admin）
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private MerchantInfoService merchantInfoService;

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private CommentService commentService;

    /**
     * 获取系统统计数据
     * GET /api/admin/stats
     */
    @GetMapping("/stats")
    @RequiresPermission(userTypes = {3}, requireLogin = false)
    public Result<Map<String, Object>> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 统计学生用户数
        List<User> students = userService.list(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getUserType, 1)
        );
        stats.put("studentCount", students != null ? students.size() : 0);
        
        // 统计商家数
        List<MerchantInfo> merchants = merchantInfoService.list();
        stats.put("merchantCount", merchants != null ? merchants.size() : 0);
        
        // 统计今日订单数
        List<Order> todayOrders = orderService.list(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order>()
                .ge(Order::getCreatedAt, java.time.LocalDateTime.now().toLocalDate().atStartOfDay())
        );
        stats.put("todayOrders", todayOrders != null ? todayOrders.size() : 0);
        
        // 统计今日销售额
        double todaySales = 0;
        if (todayOrders != null) {
            for (Order order : todayOrders) {
                if (order.getTotalAmount() != null) {
                    todaySales += order.getTotalAmount().doubleValue();
                }
            }
        }
        stats.put("todaySales", todaySales);
        
        // 补充一些其他统计数据（备用）
        stats.put("productCount", productService.count());
        stats.put("commentCount", commentService.count());
        
        return Result.success(stats);
    }

    /**
     * 获取所有学生列表（分页）
     * GET /api/admin/students
     */
    @GetMapping("/students")
    @RequiresPermission(userTypes = {3}, requireLogin = false)
    public Result<List<User>> getStudents(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User> wrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(User::getUserType, 1);
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> 
                w.like(User::getUsername, keyword)
                 .or()
                 .like(User::getPhone, keyword)
            );
        }
        
        wrapper.orderByDesc(User::getCreatedAt);
        
        List<User> students = userService.list(wrapper);
        return Result.success(students);
    }

    /**
     * 获取所有商家列表（分页）
     * GET /api/admin/merchants
     */
    @GetMapping("/merchants")
    @RequiresPermission(userTypes = {3}, requireLogin = false)
    public Result<List<MerchantInfo>> getMerchants(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MerchantInfo> wrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> 
                w.like(MerchantInfo::getShopName, keyword)
                 .or()
                 .like(MerchantInfo::getContactPhone, keyword)
            );
        }
        
        wrapper.orderByDesc(MerchantInfo::getCreatedAt);
        
        List<MerchantInfo> merchants = merchantInfoService.list(wrapper);
        return Result.success(merchants);
    }
}
