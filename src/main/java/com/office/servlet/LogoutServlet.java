package com.office.servlet;

import com.office.entity.User;
import com.office.service.LogService;
import com.office.util.Constants;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 退出登录控制器
 */
@WebServlet("/logout")
public class LogoutServlet extends BaseServlet {

    private final LogService logService = new LogService();

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getLoginUser(request);
        if (user != null) {
            logService.record(user.getId(), user.getRealName(), Constants.LOG_MODULE_SYSTEM,
                    "用户退出系统", null);
        }
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        redirect(request, response, "/login.jsp?msg=logout");
    }
}
