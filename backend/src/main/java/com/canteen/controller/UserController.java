// 用户相关接口
package com.canteen.controller;

import com.canteen.annotation.RequiresPermission;
import com.canteen.dto.UserLoginDTO;
import com.canteen.dto.UserRegisterDTO;
import com.canteen.entity.User;
import com.canteen.service.UserService;
import com.canteen.util.Result;
import org.springframework.web.bind.annotation.*;

/**
 * 用户接口控制器
 * 接口前缀：/user（因server.context-path=/api，最终路径：/api/user）
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    // 构造器注入（推荐）
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户登录
     * POST /api/user/login
     * 请求体：{"phone":"13800138001","password":"123456"}
     */
    @PostMapping("/login")
    public Result<java.util.Map<String, Object>> login(@RequestBody UserLoginDTO loginDTO) {
        Result<User> userResult = userService.login(loginDTO.getPhone(), loginDTO.getPassword());
        if (userResult.getCode() == 200) {
            // 生成token（这里简化处理，实际应该使用JWT）
            String token = "mock-token-" + System.currentTimeMillis();
            // 构建响应数据
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("token", token);
            response.put("userInfo", userResult.getData());
            response.put("role", userResult.getData().getUserType() == 1 ? "student" : userResult.getData().getUserType() == 2 ? "merchant" : "admin");
            return Result.success(response);
        }
        return Result.error(userResult.getMsg());
    }

    /**
     * 用户注册
     * POST /api/user/register
     * 请求体：{"username":"2023001","password":"123456","phone":"13800138001","userType":1}
     */
    @PostMapping("/register")
    public Result<User> register(@RequestBody UserRegisterDTO registerDTO) {
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPasswordHash(registerDTO.getPassword()); // 前端传password，后端加密
        user.setPhone(registerDTO.getPhone());
        user.setUserType(registerDTO.getUserType());
        return userService.register(user);
    }

    /**
     * 根据ID查询用户
     * GET /api/user/{id}
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
}