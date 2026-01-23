//商家模块接口
package com.canteen.controller;

import com.canteen.entity.MerchantCertification;
import com.canteen.entity.MerchantInfo;
import com.canteen.service.MerchantInfoService;
import com.canteen.util.Result;
import org.springframework.web.bind.annotation.*;

/**
 * 商家接口控制器
 * 接口前缀：/merchant（最终路径：/api/merchant）
 */
@RestController
@RequestMapping("/merchant")
public class MerchantController {

    private final MerchantInfoService merchantInfoService;

    public MerchantController(MerchantInfoService merchantInfoService) {
        this.merchantInfoService = merchantInfoService;
    }

    /**
     * 根据用户ID查询商家信息
     * GET /api/merchant/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public Result<MerchantInfo> getMerchantByUserId(@PathVariable Long userId) {
        return merchantInfoService.getMerchantByUserId(userId);
    }

    /**
     * 根据ID查询商家信息
     * GET /api/merchant/{id}
     */
    @GetMapping("/{id}")
    public Result<MerchantInfo> getMerchantById(@PathVariable Long id) {
        MerchantInfo merchantInfo = merchantInfoService.getById(id);
        if (merchantInfo == null) {
            return Result.notFound("商家不存在");
        }
        return Result.success(merchantInfo);
    }

    /**
     * 修改商家信息
     * PUT /api/merchant
     */
    @PutMapping
    public Result<MerchantInfo> updateMerchantInfo(@RequestBody MerchantInfo merchantInfo) {
        return merchantInfoService.updateMerchantInfo(merchantInfo);
    }

    /**
     * 提交商家认证
     * POST /api/merchant/certification
     */
    @PostMapping("/certification")
    public Result<MerchantCertification> submitCertification(@RequestBody MerchantCertification certification) {
        return merchantInfoService.submitCertification(certification);
    }

    /**
     * 查询商家认证信息
     * GET /api/merchant/certification/{merchantId}
     */
    @GetMapping("/certification/{merchantId}")
    public Result<MerchantCertification> getCertificationByMerchantId(@PathVariable Long merchantId) {
        return merchantInfoService.getCertificationByMerchantId(merchantId);
    }

    /**
     * 审核商家认证（管理员）
     * PUT /api/merchant/certification/review/{certId}
     */
    @PutMapping("/certification/review/{certId}")
    public Result<Boolean> reviewCertification(
            @PathVariable Long certId,
            @RequestParam String status,
            @RequestParam(required = false) String notes,
            @RequestParam Long reviewerId
    ) {
        return merchantInfoService.reviewCertification(certId, status, notes, reviewerId);
    }
}