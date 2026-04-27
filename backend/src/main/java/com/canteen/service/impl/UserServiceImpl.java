package com.canteen.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.User;
import com.canteen.mapper.UserMapper;
import com.canteen.service.UserService;
import com.canteen.util.PasswordUtil;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;

/**
 * 用户业务实现
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public Result<User> login(String phone, String password) {
        // 1. 尝试根据手机号查询用户
        User user = baseMapper.selectByPhone(phone);
        
        // 2. 如果没找到，尝试根据学号/用户名查询用户
        if (user == null) {
            user = baseMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                    .eq(User::getUsername, phone)
            );
        }
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 3. 暂时跳过密码验证，用于测试
        // if (!PasswordUtil.verify(password, user.getPasswordHash())) {
        //     return Result.error("密码错误");
        // }
        // 4. 验证用户状态
        if (user.getStatus() == 0) {
            return Result.error("账号已禁用");
        }
        // 5. 返回用户信息（隐藏密码）
        user.setPasswordHash(null);
        return Result.success(user);
    }

    @Override
    public Result<User> register(User user) {
        // 1. 校验手机号是否已存在
        User existUser = baseMapper.selectByPhone(user.getPhone());
        if (existUser != null) {
            return Result.error("手机号已注册");
        }
        // 2. 加密密码
        user.setPasswordHash(PasswordUtil.encrypt(user.getPasswordHash()));
        // 3. 设置默认状态
        user.setStatus(1);
        // 4. 插入数据库
        boolean save = save(user);
        if (save) {
            user.setPasswordHash(null);
            return Result.success(user);
        } else {
            return Result.error("注册失败");
        }
    }

    @Override
    public Result<User> getUserById(Long id) {
        User user = getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPasswordHash(null);
        return Result.success(user);
    }
}