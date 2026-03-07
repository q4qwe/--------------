package com.canteen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.CampusZone;
import com.canteen.mapper.CampusZoneMapper;
import com.canteen.service.CampusZoneService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 校园专区Service实现类
 */
@Service
public class CampusZoneServiceImpl extends ServiceImpl<CampusZoneMapper, CampusZone> implements CampusZoneService {
    
    @Override
    public List<CampusZone> getByCategory(String category) {
        QueryWrapper<CampusZone> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1); // 只查询显示中的
        
        if (category != null && !category.equals("all")) {
            queryWrapper.eq("category", category);
        }
        
        queryWrapper.orderByAsc("category").orderByAsc("sort_order");
        return baseMapper.selectList(queryWrapper);
    }
    
    @Override
    public List<CampusZone> getAllActiveZones() {
        QueryWrapper<CampusZone> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.orderByAsc("category").orderByAsc("sort_order");
        return baseMapper.selectList(queryWrapper);
    }
}
