// 用户业务接口
package com.canteen.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.User;
import com.canteen.util.Result;

/**
 * 用户业务接口
 */
public interface UserService extends IService<User> {
    // 用户登录
    Result<User> login(String phone, String password);

    // 注册用户
    Result<User> register(User user);

    // 根据ID查询用户
    Result<User> getUserById(Long id);
}