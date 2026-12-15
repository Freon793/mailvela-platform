package com.mailvela.platform.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mailvela.platform.constant.SessionKeys;
import com.mailvela.platform.mapper.UserMapper;
import com.mailvela.platform.mapper.projection.AccountAccess;
import com.mailvela.platform.vo.ApiError;
import com.mailvela.platform.vo.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 进入员工管理接口前，校验当前登录用户的账号状态和管理员角色。
 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    public AdminAuthInterceptor(UserMapper userMapper, ObjectMapper objectMapper) {
        this.userMapper = userMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // 访客访问管理接口时无需创建新会话。
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute(SessionKeys.CURRENT_USER) instanceof CurrentUser currentUser)) {
            return reject(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录");
        }

        // 操作者身份来自会话。每次按其 ID 重新查库，让停用和角色变更在下次请求时生效。
        AccountAccess access = userMapper.findAccessById(currentUser.id());
        if (access == null || !access.active()) {
            session.invalidate();
            return reject(response, HttpServletResponse.SC_UNAUTHORIZED, "账号不存在或被禁用");
        }

        // 保留有效会话，用户仍需凭该会话完成首次改密。
        if (access.mustChangePassword()) {
            return reject(response, HttpServletResponse.SC_FORBIDDEN, "为保证安全，请重新设置新密码");
        }

        if (!"admin".equals(access.role())) {
            return reject(response, HttpServletResponse.SC_FORBIDDEN, "需要管理员权限");
        }

        return true;
    }

    // preHandle 返回 false 后，Controller 不会执行，拦截器需要自行写入错误响应。
    private boolean reject(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getWriter(), new ApiError(message));
        return false;
    }
}
