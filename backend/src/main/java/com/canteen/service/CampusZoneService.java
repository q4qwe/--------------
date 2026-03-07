package com.canteen.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.CampusZone;

import java.util.List;

/**
 * 校园专区Service接口
 */
public interface CampusZoneService extends IService<CampusZone> {
    
    /**
     * 根据分类获取校园专区列表
     * @param category 分类ID（null表示获取所有）
     * @return 校园专区列表
     */
    List<CampusZone> getByCategory(String category);
    
    /**
     * 获取所有显示中的校园专区
     * @return 校园专区列表
     */
    List<CampusZone> getAllActiveZones();
}
