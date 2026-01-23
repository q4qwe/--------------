// 用户积分数据库操作
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.UserPoints;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 用户积分Mapper
 */
@Mapper
public interface UserPointsMapper extends BaseMapper<UserPoints> {
    // 查询用户当前总积分
    @Select("SELECT COALESCE(SUM(points), 0) FROM user_points WHERE user_id = #{userId}")
    Integer selectTotalPointsByUserId(Long userId);
    
    // 查询用户积分明细
    java.util.List<UserPoints> selectPointsHistoryByUserId(Long userId, Integer pageNum, Integer pageSize);
}