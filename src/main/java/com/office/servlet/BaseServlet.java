package com.office.servlet;

import com.office.entity.User;
import com.office.util.Constants;
import com.office.util.PageUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Servlet 基类
 * 1. 统一获取登录用户、分页参数、整数参数等
 * 2. 提供页面转发、重定向、JSON 输出等公共方法
 * 3. 通过 ?action=xxx 分发到子类对应方法（方法名与 action 一致）
 */
public abstract class BaseServlet extends HttpServlet {

    /**
     * 统一分发：按 action 参数调用子类同名方法
     * 未指定 action 时调用默认方法 defaultAction
     */
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null || action.trim().isEmpty()) {
            // 未指定 action 时取路径信息，例如 /dept/list -> list
            String pathInfo = request.getPathInfo();
            if (pathInfo != null && pathInfo.length() > 1) {
                action = pathInfo.substring(1);
                int slash = action.indexOf('/');
                if (slash > 0) {
                    action = action.substring(0, slash);
                }
            }
        }
        if (action == null || action.trim().isEmpty()) {
            action = "defaultAction";
        }
        try {
            Method method = this.getClass().getDeclaredMethod(action,
                    HttpServletRequest.class, HttpServletResponse.class);
            method.setAccessible(true);
            method.invoke(this, request, response);
        } catch (NoSuchMethodException e) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().write("请求的方法不存在：" + action);
        } catch (IllegalAccessException | InvocationTargetException e) {
            Throwable cause = e instanceof InvocationTargetException
                    ? ((InvocationTargetException) e).getTargetException() : e;
            cause.printStackTrace();
            throw new ServletException(cause);
        }
    }

    /**
     * 子类未指定 action 时的默认处理
     */
    protected void defaultAction(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showMessage(request, response, "未知操作", "请通过正确的入口访问功能页面", "/index.jsp");
    }

    /**
     * 获取当前登录用户
     */
    protected User getLoginUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (User) session.getAttribute(Constants.SESSION_USER);
    }

    /**
     * 获取字符串参数，空串转为 null
     */
    protected String getString(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null) {
            return null;
        }
        value = value.trim();
        return value.isEmpty() ? null : value;
    }

    /**
     * 获取字符串参数（带默认值）
     */
    protected String getString(HttpServletRequest request, String name, String defaultValue) {
        String value = getString(request, name);
        return value == null ? defaultValue : value;
    }

    /**
     * 获取整型参数，解析失败返回 null
     */
    protected Integer getInteger(HttpServletRequest request, String name) {
        String value = getString(request, name);
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 获取整型参数（带默认值）
     */
    protected int getInt(HttpServletRequest request, String name, int defaultValue) {
        Integer value = getInteger(request, name);
        return value == null ? defaultValue : value;
    }

    /**
     * 获取 BigDecimal 参数，解析失败返回 null
     */
    protected java.math.BigDecimal getDecimal(HttpServletRequest request, String name) {
        String value = getString(request, name);
        if (value == null) {
            return null;
        }
        try {
            return new java.math.BigDecimal(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 读取分页页码
     */
    protected Integer getPageNum(HttpServletRequest request) {
        return getInteger(request, "pageNum");
    }

    /**
     * 读取每页条数
     */
    protected Integer getPageSize(HttpServletRequest request) {
        return getInteger(request, "pageSize");
    }

    /**
     * 把 PageUtil 的公共分页信息放入 request（JSP 分页条使用）
     */
    protected <T> void putPage(HttpServletRequest request, PageUtil<T> page) {
        request.setAttribute("page", page);
    }

    /**
     * 请求转发到 JSP
     */
    protected void forward(HttpServletRequest request, HttpServletResponse response, String jspPath)
            throws ServletException, IOException {
        request.getRequestDispatcher(jspPath).forward(request, response);
    }

    /**
     * 重定向
     */
    protected void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    /**
     * 输出 JSON 字符串
     */
    protected void writeJson(HttpServletResponse response, String json) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(json);
    }

    /**
     * 输出简单 JSON：{"success":true,"message":"..."}
     */
    protected void writeResult(HttpServletResponse response, boolean success, String message)
            throws IOException {
        String json = "{\"success\":" + success + ",\"message\":\"" + escape(message) + "\"}";
        writeJson(response, json);
    }

    /**
     * JSON 字符串转义，避免中文引号导致格式破坏
     */
    private String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\r", "").replace("\n", " ");
    }

    /**
     * 展示统一提示页
     * 操作成功/失败后跳转到提示页，再由提示页返回指定地址
     */
    protected void showMessage(HttpServletRequest request, HttpServletResponse response,
                               String title, String message, String backUrl)
            throws ServletException, IOException {
        request.setAttribute("msgTitle", title);
        request.setAttribute("msgContent", message);
        request.setAttribute("backUrl", backUrl);
        forward(request, response, "/common/message.jsp");
    }
}
