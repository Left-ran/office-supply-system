package com.office.servlet;

import com.office.entity.Apply;
import com.office.entity.User;
import com.office.service.ApplyService;
import com.office.util.Constants;
import com.office.util.PageUtil;
import com.office.util.ResultInfo;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 审批管理控制器（【精简改造】）
 * <p>
 * 【改动说明】
 * 1. 原双 scope（dept 部门主管审批 / purch 采购管理员二次审批）合并为单一审批流程
 * 2. 只保留“同意 / 驳回”操作，同意时 Service 会在事务中扣减库存
 * 3. 部门主管仅能审批本部门申请，采购管理员与系统管理员可审批全部
 * <p>
 * /audit/list   待审批申请列表
 * /audit/detail 审批处理页
 * /audit/submit 提交审批（同意 / 驳回）
 */
@WebServlet("/audit/*")
public class AuditServlet extends BaseServlet {

    private final ApplyService applyService = new ApplyService();

    /**
     * 待审批列表（状态 0 待审批）
     * 部门主管只看本部门，其他审批角色看全部
     */
    protected void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getLoginUser(request);
        String keyword = getString(request, "keyword");

        Integer deptId = null;
        if (Constants.ROLE_DEPT.equals(user.getRoleCode())) {
            deptId = user.getDeptId();
        }

        PageUtil<Apply> page = applyService.page(getPageNum(request), getPageSize(request),
                keyword, Constants.APPLY_PENDING, null, deptId);

        request.setAttribute("pageUrl", "/audit/list");
        request.setAttribute("queryString", "&keyword=" + (keyword == null ? "" : keyword));
        request.setAttribute("keyword", keyword);
        putPage(request, page);
        forward(request, response, "/WEB-INF/views/audit/auditList.jsp");
    }

    /**
     * 审批处理页
     */
    protected void detail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Apply apply = applyService.findDetail(getInteger(request, "id"));
        if (apply == null) {
            showMessage(request, response, "申请单不存在", "未查询到对应的申请单信息", "/audit/list");
            return;
        }
        request.setAttribute("apply", apply);
        forward(request, response, "/WEB-INF/views/audit/auditDetail.jsp");
    }


    /**
     * 提交审批结果
     */
    protected void submit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User operator = getLoginUser(request);
        Integer applyId = getInteger(request, "applyId");
        int auditResult = getInt(request, "auditResult", Constants.AUDIT_PASS);
        String remark = getString(request, "remark");

        ResultInfo<Void> result = applyService.audit(applyId, auditResult, remark, operator);
        showMessage(request, response, result.isSuccess() ? "审批完成" : "审批失败",
                result.getMessage(), "/audit/list");
    }
}
