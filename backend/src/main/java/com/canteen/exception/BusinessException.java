// 自定义业务异常（如“用户不存在”）
package com.canteen.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 自定义业务异常
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BusinessException extends RuntimeException {
    private int code;  // 异常码（匹配Result的code）

    public BusinessException(String message) {
        super(message);
        this.code = 500;  // 默认500
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    // 常用快捷构造
    public static BusinessException badRequest(String msg) {
        return new BusinessException(400, msg);
    }

    public static BusinessException unAuthorized(String msg) {
        return new BusinessException(401, msg);
    }

    public static BusinessException notFound(String msg) {
        return new BusinessException(404, msg);
    }
}