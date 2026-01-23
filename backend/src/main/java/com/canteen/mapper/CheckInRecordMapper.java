// 打卡记录数据库操作
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.CheckInRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 打卡记录Mapper
 */
@Mapper
public interface CheckInRecordMapper extends BaseMapper<CheckInRecord> {
}