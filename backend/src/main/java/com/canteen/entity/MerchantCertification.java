//商家认证表实体
package com.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商家认证表实体
 */
@Data
@TableName("merchant_certification")
public class MerchantCertification {
    @TableId(type = IdType.AUTO)
    private Long id;             // 认证ID
    private Long merchantId;     // 商家ID
    private String idCardFront;  // 身份证正面
    private String idCardBack;   // 身份证反面
    private String businessLicense; // 营业执照
    private String hygieneLicense;  // 卫生许可证
    private String certStatus;   // 认证状态: pending/approved/rejected
    private String certNotes;    // 认证备注
    private LocalDateTime submittedAt; // 提交时间
    private LocalDateTime reviewedAt;  // 审核时间
    private Long reviewerId;     // 审核人ID
}