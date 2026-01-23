// 权限拦截器
package com.canteen.interceptor;

import com.canteen.annotation.RequiresPermission;
import com.canteen.util.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 权限拦截器
 * 用于验证接口访问权限
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;

    public AuthInterceptor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 如果不是方法处理，直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequiresPermission annotation = handlerMethod.getMethodAnnotation(RequiresPermission.class);

        // 如果没有权限注解，直接放行
        if (annotation == null) {
            // 检查类上是否有权限注解
            annotation = handlerMethod.getBeanType().getAnnotation(RequiresPermission.class);
            if (annotation == null) {
                return true;
            }
        }

        // 1. 检查是否需要登录
        if (annotation.requireLogin()) {
            // 从请求头获取token或用户信息
            // 这里简化处理，实际项目中应该从token中解析用户信息
            Integer userType = getCurrentUserType(request);
            Long userId = getCurrentUserId(request);

            if (userType == null || userId == null) {
                sendErrorResponse(response, "未登录或登录已过期");
                return false;
            }

            // 2. 检查用户类型是否允许访问
            int[] allowedUserTypes = annotation.userTypes();
            if (allowedUserTypes.length > 0) {
                boolean hasPermission = false;
                for (int allowedType : allowedUserTypes) {
                    if (allowedType == userType) {
                        hasPermission = true;
                        break;
                    }
                }
                if (!hasPermission) {
                    sendErrorResponse(response, "权限不足，无法访问该接口");
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * 从请求中获取当前用户类型
     * 实际项目中应该从token或会话中获取
     */
    private Integer getCurrentUserType(HttpServletRequest request) {
        // 简化实现，实际应该从token中解析
        String userTypeStr = request.getHeader("User-Type");
        if (userTypeStr != null) {
            try {
                return Integer.parseInt(userTypeStr);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 从请求中获取当前用户ID
     * 实际项目中应该从token或会话中获取
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        // 简化实现，实际应该从token中解析
        String userIdStr = request.getHeader("User-ID");
        if (userIdStr != null) {
            try {
                return Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 发送错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json; charset=utf-8");
        PrintWriter writer = response.getWriter();
        writer.write(objectMapper.writeValueAsString(Result.error(message)));
        writer.flush();
        writer.close();
    }
}