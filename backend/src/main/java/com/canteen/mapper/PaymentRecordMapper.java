// 支付记录数据库操作
package com.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 支付记录Mapper
 */
@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {
    // 根据订单号查询支付记录
    PaymentRecord selectByOrderNo(String orderNo);
    
    // 根据交易ID查询支付记录
    PaymentRecord selectByTransactionId(String transactionId);
}