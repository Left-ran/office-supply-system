package com.office.servlet;

import com.office.entity.User;
import com.office.service.LogService;
import com.office.service.UserService;
import com.office.util.Constants;
import com.office.util.ResultInfo;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录控制器
 * 只负责接收参数、调用 Service、保存 session、页面跳转
 */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private final UserService userService = new UserService();
    private final LogService logService = new LogService();

    @Override
    protected void defaultAction(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // GET 访问登录接口时回到登录页
        forward(request, response, "/login.jsp");
    }

    /**
     * 处理登录表单提交
     */
    protected void doLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = getString(request, "username");
        String password = getString(request, "password");

        ResultInfo<User> result = userService.login(username, password);
        if (!result.isSuccess()) {
            // 登录失败：回显账号与错误提示
            request.setAttribute("errorMsg", result.getMessage());
            request.setAttribute("username", username);
            forward(request, response, "/login.jsp");
            return;
        }

        // 登录成功：写入 session
        User user = result.getData();
        HttpSession session = request.getSession(true);
        session.setAttribute(Constants.SESSION_USER, user);

        // 记录登录日志
        logService.record(user.getId(), user.getRealName(), Constants.LOG_MODULE_SYSTEM,
                "用户登录系统", null);

        // 跳转首页
        redirect(request, response, "/index.jsp");
    }
}
