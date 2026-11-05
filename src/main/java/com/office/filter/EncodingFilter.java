package com.office.filter;

import com.office.util.IpUtil;
import com.office.util.RequestContext;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * 全局编码过滤器
 * 1. 统一设置请求/响应编码为 UTF-8，解决中文乱码
 * 2. 顺带把客户端 IP 放入 ThreadLocal，供 Service 层写操作日志使用
 */
@WebFilter(filterName = "encodingFilter", urlPatterns = "/*")
public class EncodingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需额外初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // 统一编码
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        // 记录客户端 IP
        if (request instanceof HttpServletRequest) {
            RequestContext.setIp(IpUtil.getIp((HttpServletRequest) request));
        }
        try {
            chain.doFilter(request, response);
        } finally {
            // 清理 ThreadLocal，避免线程复用时 IP 串号
            RequestContext.clear();
        }
    }

    @Override
    public void destroy() {
        // 无需销毁逻辑
    }
}
