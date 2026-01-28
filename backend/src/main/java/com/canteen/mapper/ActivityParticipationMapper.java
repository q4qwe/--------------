package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.ActivityParticipation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 活动参与记录Mapper接口
 */
@Mapper
public interface ActivityParticipationMapper extends BaseMapper<ActivityParticipation> {
}
