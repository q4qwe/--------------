// 支付相关接口
package com.canteen.controller;

import com.canteen.annotation.RequiresPermission;
import com.canteen.entity.PaymentRecord;
import com.canteen.service.PaymentRecordService;
import com.canteen.util.Result;
import org.springframework.web.bind.annotation.*;

/**
 * 支付控制器
 * 接口前缀：/api/payment
 */
@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentRecordService paymentRecordService;

    // 构造器注入
    public PaymentController(PaymentRecordService paymentRecordService) {
        this.paymentRecordService = paymentRecordService;
    }

    /**
     * 创建支付记录
     * POST /api/payment
     */
    @PostMapping
    @RequiresPermission(userTypes = {1, 2, 3}, requireLogin = true)
    public Result<PaymentRecord> createPaymentRecord(@RequestBody PaymentRecord paymentRecord) {
        return paymentRecordService.createPaymentRecord(paymentRecord);
    }

    /**
     * 根据订单号查询支付记录
     * GET /api/payment/order/{orderNo}
     */
    @GetMapping("/order/{orderNo}")
    @RequiresPermission(userTypes = {1, 2, 3}, requireLogin = true)
    public Result<PaymentRecord> getPaymentByOrderNo(@PathVariable String orderNo) {
        return paymentRecordService.getPaymentByOrderNo(orderNo);
    }

    /**
     * 更新支付状态
     * PUT /api/payment/status
     * 请求体：{"orderNo": "20240123123456789", "status": 1, "transactionId": "123456789"}
     */
    @PutMapping("/status")
    public Result<Boolean> updatePaymentStatus(@RequestBody PaymentStatusUpdateDTO dto) {
        return paymentRecordService.updatePaymentStatus(dto.getOrderNo(), dto.getStatus(), dto.getTransactionId());
    }

    /**
     * 处理支付回调
     * POST /api/payment/callback
     * 请求体：根据第三方支付平台的回调格式
     */
    @PostMapping("/callback")
    public Result<Boolean> handlePaymentCallback(@RequestBody PaymentCallbackDTO callbackDTO) {
        return paymentRecordService.handlePaymentCallback(
                callbackDTO.getOrderNo(),
                callbackDTO.getTransactionId(),
                callbackDTO.getStatus(),
                callbackDTO.getCallbackData()
        );
    }

    // 内部静态类，用于接收请求参数
    static class PaymentStatusUpdateDTO {
        private String orderNo;
        private Integer status;
        private String transactionId;

        // Getters and Setters
        public String getOrderNo() {
            return orderNo;
        }

        public void setOrderNo(String orderNo) {
            this.orderNo = orderNo;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public String getTransactionId() {
            return transactionId;
        }

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }
    }

    // 内部静态类，用于接收支付回调参数
    static class PaymentCallbackDTO {
        private String orderNo;
        private String transactionId;
        private Integer status;
        private String callbackData;

        // Getters and Setters
        public String getOrderNo() {
            return orderNo;
        }

        public void setOrderNo(String orderNo) {
            this.orderNo = orderNo;
        }

        public String getTransactionId() {
            return transactionId;
        }

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public String getCallbackData() {
            return callbackData;
        }

        public void setCallbackData(String callbackData) {
            this.callbackData = callbackData;
        }
    }
}