package com.office.servlet;

import com.office.entity.User;
import com.office.service.ApplyService;
import com.office.service.PurchaseService;
import com.office.service.StockService;
import com.office.util.Constants;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 首页 / 主页框架控制器（【精简改造】）
 * <p>
 * 【改动说明】
 * 1. 删除 StatService 依赖，改为直接注入四个核心模块的 Service 统计
 * 2. 首页看板只保留 4 个模块的核心数字：待审批数、待入库采购单、库存种类、我的申请数
 * 3. /index/welcome -> 首页看板内容页；/index/frame -> 主框架
 */
@WebServlet("/index/*")
public class IndexServlet extends BaseServlet {

    private final ApplyService applyService = new ApplyService();
    private final PurchaseService purchaseService = new PurchaseService();
    private final StockService stockService = new StockService();

    /**
     * 首页看板
     */
    protected void welcome(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getLoginUser(request);
        String roleCode = user == null ? Constants.ROLE_EMP : user.getRoleCode();

        // 待审批数量：部门主管只看本部门，其他管理角色看全部
        Integer deptId = Constants.ROLE_DEPT.equals(roleCode) ? user.getDeptId() : null;
        request.setAttribute("pendingCount", applyService.countPending(deptId));

        // 待入库采购单数量
        request.setAttribute("pendingInbound", purchaseService.countPendingInbound());

        // 库存种类数、库存预警数
        request.setAttribute("stockKinds", stockService.countAll());
        request.setAttribute("warningCount", stockService.countWarning());

        // 我的申请数（当前登录用户）
        request.setAttribute("myApplyCount", user == null ? 0L : applyService.countMine(user.getId()));

        forward(request, response, "/WEB-INF/views/welcome.jsp");
    }

    /**
     * 主框架
     */
    protected void frame(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        forward(request, response, "/index.jsp");
    }

    @Override
    protected void defaultAction(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        welcome(request, response);
    }
}

