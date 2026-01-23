//取消订单
package com.canteen.dto;

import lombok.Data;

/**
 * 取消订单入参DTO
 */
@Data
public class CancelOrderDTO {
    private String reason; // 取消原因
}