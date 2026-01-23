// 用户数据库操作
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper
 */
@Mapper  // 标记为MyBatis Mapper
public interface UserMapper extends BaseMapper<User> {
    // 基础CRUD由BaseMapper提供，无需手写
    // 自定义查询示例：根据手机号查询用户
    User selectByPhone(String phone);
}