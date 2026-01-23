//商家信息业务接口
package com.canteen.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.canteen.entity.MerchantInfo;
import com.canteen.entity.MerchantCertification;
import com.canteen.util.Result;

/**
 * 商家信息业务接口
 */
public interface MerchantInfoService extends IService<MerchantInfo> {
    // 根据用户ID查询商家信息
    Result<MerchantInfo> getMerchantByUserId(Long userId);

    // 修改商家信息
    Result<MerchantInfo> updateMerchantInfo(MerchantInfo merchantInfo);

    // 提交商家认证
    Result<MerchantCertification> submitCertification(MerchantCertification certification);

    // 查询商家认证信息
    Result<MerchantCertification> getCertificationByMerchantId(Long merchantId);

    // 审核商家认证（管理员）
    Result<Boolean> reviewCertification(Long certId, String status, String notes, Long reviewerId);
}