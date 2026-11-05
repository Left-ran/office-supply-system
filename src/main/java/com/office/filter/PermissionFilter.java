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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 权限拦截过滤器
 * 按 URL 前缀匹配所需角色，未授权的用户被拦截并跳转无权限提示页
 * 系统管理员（ADMIN）默认拥有所有权限
 */
@WebFilter(filterName = "permissionFilter", urlPatterns = "/*")
public class PermissionFilter implements Filter {

    /**
     * URL 前缀 -> 允许访问的角色编码集合
     * <p>
     * 【精简改造】只保留四个核心模块的权限矩阵：
     * 采购管理 / 库存管理 / 领用管理 / 审批管理
     */
    private static final Map<String, Set<String>> PERMISSION_MAP = new HashMap<>();

    static {
        // 采购管理：采购管理员制单，仓库管理员入库，管理员全部
        PERMISSION_MAP.put("/purchase/", roleSet(Constants.ROLE_ADMIN, Constants.ROLE_PURCH,
                Constants.ROLE_STOCK));

        // 库存管理：仓库管理员入库与查询，采购管理员查看，管理员全部
        PERMISSION_MAP.put("/stock/", roleSet(Constants.ROLE_ADMIN, Constants.ROLE_STOCK,
                Constants.ROLE_PURCH));

        // 领用管理：所有角色都能提交与查看（数据范围在 Service 层按角色过滤）
        PERMISSION_MAP.put("/apply/", roleSet(Constants.ROLE_ADMIN, Constants.ROLE_EMP,
                Constants.ROLE_DEPT, Constants.ROLE_PURCH, Constants.ROLE_STOCK));
        // 审批管理：管理人员（部门主管 / 采购管理员 / 系统管理员）
        PERMISSION_MAP.put("/audit/", roleSet(Constants.ROLE_ADMIN, Constants.ROLE_DEPT,
                Constants.ROLE_PURCH));
    }


    private static Set<String> roleSet(String... roles) {
        return new HashSet<>(Arrays.asList(roles));
    }

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需初始化
    }


    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        String path = request.getRequestURI().substring(request.getContextPath().length());
        HttpSession session = request.getSession(false);
        User loginUser = session == null ? null : (User) session.getAttribute(Constants.SESSION_USER);

        // 未登录时交由 LoginFilter 处理，这里直接放行
        if (loginUser == null) {
            chain.doFilter(request, response);
            return;
        }

        // 系统管理员放行全部
        if (Constants.ROLE_ADMIN.equals(loginUser.getRoleCode())) {
            chain.doFilter(request, response);
            return;
        }

        // 找到匹配的权限规则
        for (Map.Entry<String, Set<String>> entry : PERMISSION_MAP.entrySet()) {
            if (path.startsWith(entry.getKey())) {
                if (entry.getValue().contains(loginUser.getRoleCode())) {
                    chain.doFilter(request, response);
                } else {
                    deny(request, response);
                }
                return;
            }
        }
        // 没有匹配规则的路径默认放行
        chain.doFilter(request, response);
    }

    /**
     * 无权限处理
     */
    private void deny(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if ("XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":false,\"message\":\"您没有访问该功能的权限\"}");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/noPermission.jsp");
    }

    @Override
    public void destroy() {
        // 无需销毁
    }
}
