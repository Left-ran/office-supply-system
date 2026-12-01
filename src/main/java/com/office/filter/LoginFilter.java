package com.office.filter;

import com.office.entity.User;
import com.office.util.Constants;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 登录拦截过滤器
 * 1. 未登录访问受保护资源时跳转到登录页
 * 2. 登录页、登录/退出接口、静态资源放行
 */
@WebFilter(filterName = "loginFilter", urlPatterns = "/*")
public class LoginFilter implements Filter {

    /**
     * 无需登录即可访问的路径前缀
     * <p>
     * 【修改 / 排查记录】本过滤器映射的是 urlPatterns = "/*"，会拦截所有请求。
     * 当访问 /hello 时，未登录用户会被 sendRedirect 到 login.jsp，
     * 请求根本不会进入 HelloServlet，因此控制台看不到 init / doGet 日志。
     * 解决方式：把实验用的 /hello 加入白名单，使其跳过登录校验。
     */
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/login.jsp", "/login", "/logout", "/css/", "/js/", "/images/", "/favicon.ico",
            "/hello"        // 【新增】HelloServlet 实验接口，免登录访问
    );

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需初始化
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        // 当前请求路径（不含上下文路径）
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = uri.substring(contextPath.length());

        // 白名单直接放行
        if (isWhiteList(path)) {
            chain.doFilter(request, response);
            return;
        }

        // 检查 session 中的登录用户
        HttpSession session = request.getSession(false);
        User loginUser = session == null ? null : (User) session.getAttribute(Constants.SESSION_USER);

        if (loginUser == null) {
            // 未登录：AJAX 请求返回 JSON 提示，普通请求重定向到登录页
            if (isAjax(request)) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"登录已失效，请重新登录\",\"needLogin\":true}");
            } else {
                response.sendRedirect(contextPath + "/login.jsp?msg=timeout");
            }
            return;
        }

        chain.doFilter(request, response);
    }

    /**
     * 判断是否白名单路径
     */
    private boolean isWhiteList(String path) {
        if (path == null || path.isEmpty() || "/".equals(path)) {
            // 根路径由欢迎页处理，放行到 login.jsp
            return true;
        }
        for (String white : WHITE_LIST) {
            if (path.startsWith(white)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否 AJAX 请求
     */
    private boolean isAjax(HttpServletRequest request) {
        String header = request.getHeader("X-Requested-With");
        return "XMLHttpRequest".equalsIgnoreCase(header);
    }

    @Override
    public void destroy() {
        // 无需销毁
    }
}
