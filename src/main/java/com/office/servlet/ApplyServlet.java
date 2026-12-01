package com.office.servlet;

import com.office.dao.GoodsDao;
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
import java.util.Collections;

/**
 * 领用管理控制器（【精简改造】）
 * <p>
 * 【改动说明】
 * 1. 删除 GoodsService 依赖（该类已随基础数据模块裁剪删除），
 * 改为直接使用 GoodsDao.findAllEnabled() 获取物品下拉数据
 * 2. 删除“借用”相关参数处理，提交申请固定为领用类型
 * 3. 保留：申请列表、提交申请页、提交申请、申请详情
 * <p>
 * /apply/list   申请记录列表（员工只看自己，主管看本部门）
 * /apply/toAdd  提交领用申请页
 * /apply/submit 提交申请
 * /apply/detail 申请详情
 */
@WebServlet("/apply/*")
public class ApplyServlet extends BaseServlet {

    private final ApplyService applyService = new ApplyService();
    /**
     * 【改动】直接使用 DAO 获取物品下拉数据，不再依赖已删除的 GoodsService
     */
    private final GoodsDao goodsDao = new GoodsDao();

    /**
     * 申请记录列表：员工只看自己，主管看本部门，其他角色看全部
     */
    protected void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getLoginUser(request);
        String keyword = getString(request, "keyword");
        Integer status = getInteger(request, "status");

        Integer applyUser = null;
        Integer deptId = null;
        if (Constants.ROLE_EMP.equals(user.getRoleCode())) {
            // 普通员工只能查看自己提交的申请
            applyUser = user.getId();
        } else if (Constants.ROLE_DEPT.equals(user.getRoleCode())) {
            // 部门主管查看本部门申请
            deptId = user.getDeptId();
        }

        PageUtil<Apply> page = applyService.page(getPageNum(request), getPageSize(request),
                keyword, status, applyUser, deptId);

        request.setAttribute("pageUrl", "/apply/list");
        request.setAttribute("queryString", "&keyword=" + (keyword == null ? "" : keyword)
                + "&status=" + (status == null ? "" : status));
        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);
        putPage(request, page);
        forward(request, response, "/WEB-INF/views/apply/applyList.jsp");
    }

    /**
     * 提交领用申请页面
     */
    protected void toAdd(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 【改动】改用 GoodsDao 直接查询启用物品
        try {
            request.setAttribute("goodsList", goodsDao.findAllEnabled());
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("goodsList", Collections.emptyList());
        }
        forward(request, response, "/WEB-INF/views/apply/applyForm.jsp");
    }

    /**
     * 提交领用申请
     */
    protected void submit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User operator = getLoginUser(request);
        Apply apply = new Apply();
        apply.setReason(getString(request, "reason"));
        apply.setRemark(getString(request, "remark"));

        Integer[] goodsIds = parseIntArray(request.getParameterValues("goodsId"));
        Integer[] nums = parseIntArray(request.getParameterValues("num"));

        ResultInfo<String> result = applyService.submit(apply, goodsIds, nums, operator);
        showMessage(request, response, result.isSuccess() ? "提交成功" : "提交失败",
                result.getMessage(), "/apply/list");
    }

    /**
     * 申请详情（含明细、审批信息）
     */
    protected void detail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Apply apply = applyService.findDetail(getInteger(request, "id"));
        if (apply == null) {
            showMessage(request, response, "申请单不存在", "未查询到对应的申请单信息", "/apply/list");
            return;
        }
        request.setAttribute("apply", apply);
        forward(request, response, "/WEB-INF/views/apply/applyDetail.jsp");
    }

    /**
     * 字符串数组转整型数组
     */
    private Integer[] parseIntArray(String[] values) {
        if (values == null) {
            return new Integer[0];
        }
        Integer[] result = new Integer[values.length];
        for (int i = 0; i < values.length; i++) {
            String value = values[i] == null ? "" : values[i].trim();
            if (value.isEmpty()) {
                result[i] = null;
            } else {
                try {
                    result[i] = Integer.valueOf(value);
                } catch (NumberFormatException e) {
                    result[i] = null;
                }
            }
        }
        return result;
    }
}

