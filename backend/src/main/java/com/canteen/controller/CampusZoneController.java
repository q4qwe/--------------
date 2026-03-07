package com.canteen.controller;

import com.canteen.entity.CampusZone;
import com.canteen.service.CampusZoneService;
import com.canteen.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 校园专区Controller
 */
@RestController
@RequestMapping("/campus-zone")
public class CampusZoneController {
    
    @Autowired
    private CampusZoneService campusZoneService;
    
    /**
     * 获取校园专区列表
     * @param category 分类ID（可选，all表示所有分类）
     * @return 校园专区列表
     */
    @GetMapping("/list")
    public Result<List<CampusZone>> getCampusZoneList(
            @RequestParam(value = "category", defaultValue = "all") String category) {
        try {
            List<CampusZone> zones = campusZoneService.getByCategory(category);
            return Result.success(zones);
        } catch (Exception e) {
            return Result.error("获取校园专区列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有显示中的校园专区
     * @return 校园专区列表
     */
    @GetMapping("/all")
    public Result<List<CampusZone>> getAllActiveZones() {
        try {
            List<CampusZone> zones = campusZoneService.getAllActiveZones();
            return Result.success(zones);
        } catch (Exception e) {
            return Result.error("获取校园专区列表失败: " + e.getMessage());
        }
    }
}
