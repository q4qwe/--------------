//商家信息业务实现
package com.canteen.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.canteen.entity.MerchantCertification;
import com.canteen.entity.MerchantInfo;
import com.canteen.exception.BusinessException;
import com.canteen.mapper.MerchantCertificationMapper;
import com.canteen.mapper.MerchantInfoMapper;
import com.canteen.service.MerchantInfoService;
import com.canteen.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 商家信息业务实现
 */
@Service
public class MerchantInfoServiceImpl extends ServiceImpl<MerchantInfoMapper, MerchantInfo>
        implements MerchantInfoService {

    private final MerchantCertificationMapper certificationMapper;

    public MerchantInfoServiceImpl(MerchantCertificationMapper certificationMapper) {
        this.certificationMapper = certificationMapper;
    }

    @Override
    public Result<MerchantInfo> getMerchantByUserId(Long userId) {
        LambdaQueryWrapper<MerchantInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MerchantInfo::getUserId, userId);
        MerchantInfo merchantInfo = getOne(wrapper);
        if (merchantInfo == null) {
            return Result.notFound("商家信息不存在");
        }
        return Result.success(merchantInfo);
    }

    @Override
    public Result<MerchantInfo> updateMerchantInfo(MerchantInfo merchantInfo) {
        if (merchantInfo.getId() == null) {
            return Result.badRequest("商家ID不能为空");
        }
        boolean update = updateById(merchantInfo);
        if (update) {
            return Result.success(getById(merchantInfo.getId()));
        } else {
            return Result.error("修改商家信息失败");
        }
    }

    @Override
    @Transactional
    public Result<MerchantCertification> submitCertification(MerchantCertification certification) {
        if (certification.getMerchantId() == null) {
            return Result.badRequest("商家ID不能为空");
        }
        // 检查是否已提交认证
        LambdaQueryWrapper<MerchantCertification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MerchantCertification::getMerchantId, certification.getMerchantId());
        MerchantCertification exist = certificationMapper.selectOne(wrapper);
        if (exist != null && "pending".equals(exist.getCertStatus())) {
            return Result.error("已有待审核的认证申请，请勿重复提交");
        }
        // 设置默认值
        certification.setCertStatus("pending");
        certification.setSubmittedAt(LocalDateTime.now());
        int insert = certificationMapper.insert(certification);
        if (insert > 0) {
            return Result.success(certification);
        } else {
            return Result.error("提交认证失败");
        }
    }

    @Override
    public Result<MerchantCertification> getCertificationByMerchantId(Long merchantId) {
        LambdaQueryWrapper<MerchantCertification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MerchantCertification::getMerchantId, merchantId);
        MerchantCertification certification = certificationMapper.selectOne(wrapper);
        if (certification == null) {
            return Result.notFound("认证信息不存在");
        }
        return Result.success(certification);
    }

    @Override
    @Transactional
    public Result<Boolean> reviewCertification(Long certId, String status, String notes, Long reviewerId) {
        MerchantCertification certification = certificationMapper.selectById(certId);
        if (certification == null) {
            throw new BusinessException("认证记录不存在");
        }
        if (!"pending".equals(certification.getCertStatus())) {
            throw new BusinessException("该认证已审核，无法重复操作");
        }
        if (!"approved".equals(status) && !"rejected".equals(status)) {
            throw new BusinessException("审核状态只能是approved或rejected");
        }
        // 更新认证信息
        certification.setCertStatus(status);
        certification.setCertNotes(notes);
        certification.setReviewedAt(LocalDateTime.now());
        certification.setReviewerId(reviewerId);
        int update = certificationMapper.updateById(certification);
        return Result.success(update > 0);
    }
}