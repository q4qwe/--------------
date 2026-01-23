// 权限校验注解
package com.canteen.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 权限校验注解
 * 用于标记需要权限验证的接口方法
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresPermission {
    /**
     * 允许访问的用户类型列表
     * 1-学生，2-商家，3-管理员，4-配送员
     */
    int[] userTypes() default {};
    
    /**
     * 是否需要登录
     */
    boolean requireLogin() default true;
}