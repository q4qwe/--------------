// 统一响应结果
package com.canteen.util;

import lombok.Data;

/**
 * 统一响应结果类
 * @param <T> 响应数据类型
 */
@Data
public class Result<T> {
    // 响应码：200成功，500失败，400参数错误，401未登录，404不存在
    private int code;
    // 响应消息
    private String msg;
    // 响应数据
    private T data;

    // 私有构造
    private Result(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // 成功（无数据）
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    // 成功（有数据）
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    // 失败（自定义码+消息）
    public static <T> Result<T> error(int code, String msg) {
        return new Result<>(code, msg, null);
    }

    // 失败（默认500）
    public static <T> Result<T> error(String msg) {
        return new Result<>(500, msg, null);
    }

    // 参数错误（400）
    public static <T> Result<T> badRequest(String msg) {
        return new Result<>(400, msg, null);
    }

    // 未登录（401）
    public static <T> Result<T> unAuthorized(String msg) {
        return new Result<>(401, msg, null);
    }

    // 资源不存在（404）
    public static <T> Result<T> notFound(String msg) {
        return new Result<>(404, msg, null);
    }
}