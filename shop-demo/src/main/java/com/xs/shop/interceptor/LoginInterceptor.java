package com.xs.shop.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器
 * 检查用户是否已登录
 * @author xs
 * @since 2026-03-04
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    /**
     * 会话中用户属性的 key
     */
    private static final String USER_SESSION_KEY = "currentUser";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        Object currentUser = session.getAttribute(USER_SESSION_KEY);

        if (currentUser == null) {
            // 未登录，重定向到登录页
            String requestURI = request.getRequestURI();
            // 如果是 AJAX 请求，返回 401
            if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"请先登录\"}");
                return false;
            }
            // 保存原始请求路径
            session.setAttribute("redirectUrl", requestURI);
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        return true;
    }
}
