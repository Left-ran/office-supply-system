package com.office.servlet;

import com.office.dao.GoodsDao;
import com.office.dao.SupplierDao;
import com.office.entity.PurchaseOrder;
import com.office.entity.User;
import com.office.service.PurchaseService;
import com.office.util.PageUtil;
import com.office.util.ResultInfo;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;

/**
 * 采购管理控制器（【精简改造】）
 * <p>
 * 【改动说明】
 * 1. 删除 GoodsService / SupplierService 依赖（GoodsService 已裁剪），
 * 改为直接使用 GoodsDao / SupplierDao 获取下拉数据
 * 2. 删除采购单审批方法 audit()，精简后采购单新建即为“待入库”，不需要审批
 * 3. 保留：采购记录列表、新增采购单、提交采购单、采购单详情、采购入库
 * <p>
 * /purchase/list     采购记录
 * /purchase/toAdd    新增采购单
 * /purchase/submit   提交采购单
 * /purchase/detail   采购单详情
 * /purchase/inbound  采购入库（增加库存）
 */
@WebServlet("/purchase/*")
public class PurchaseServlet extends BaseServlet {

    private final PurchaseService purchaseService = new PurchaseService();
    /**
     * 【改动】直接使用 DAO，不再依赖已删除的 GoodsService / SupplierService
     */
    private final SupplierDao supplierDao = new SupplierDao();
    private final GoodsDao goodsDao = new GoodsDao();

    /**
     * 采购记录列表（分页，可按关键字/状态过滤）
     */
    protected void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = getString(request, "keyword");
        Integer status = getInteger(request, "status");

        PageUtil<PurchaseOrder> page = purchaseService.page(getPageNum(request), getPageSize(request),
                keyword, status, null);

        request.setAttribute("pageUrl", "/purchase/list");
        request.setAttribute("queryString", "&keyword=" + (keyword == null ? "" : keyword)
                + "&status=" + (status == null ? "" : status));
        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);
        putPage(request, page);
        forward(request, response, "/WEB-INF/views/purchase/purchaseList.jsp");
    }

    /**
     * 新增采购单页面
     */
    protected void toAdd(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("supplierList", supplierDao.findAllEnabled());
            request.setAttribute("goodsList", goodsDao.findAllEnabled());
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("supplierList", Collections.emptyList());
            request.setAttribute("goodsList", Collections.emptyList());
        }
        forward(request, response, "/WEB-INF/views/purchase/purchaseForm.jsp");
    }

    /**
     * 采购单详情页面（含明细）
     */
    protected void detail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PurchaseOrder order = purchaseService.findDetail(getInteger(request, "id"));
        if (order == null) {
            showMessage(request, response, "采购单不存在", "未查询到对应的采购单信息", "/purchase/list");
            return;
        }
        request.setAttribute("order", order);
        forward(request, response, "/WEB-INF/views/purchase/purchaseDetail.jsp");
    }

    /**
     * 提交采购单（接收多行明细）
     */
    protected void submit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User operator = getLoginUser(request);
        PurchaseOrder order = new PurchaseOrder();
        order.setSupplierId(getInteger(request, "supplierId"));
        order.setRemark(getString(request, "remark"));

        Integer[] goodsIds = parseIntArray(request.getParameterValues("goodsId"));
        Integer[] nums = parseIntArray(request.getParameterValues("num"));
        BigDecimal[] prices = parseDecimalArray(request.getParameterValues("price"));

        ResultInfo<String> result = purchaseService.submit(order, goodsIds, nums, prices, operator);
        showMessage(request, response, result.isSuccess() ? "提交成功" : "提交失败",
                result.getMessage(), "/purchase/list");
    }

    /**
     * 采购入库（仓库管理员，事务增加库存）
     */
    protected void inbound(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User operator = getLoginUser(request);
        Integer orderId = getInteger(request, "id");

        ResultInfo<Void> result = purchaseService.inbound(orderId, operator);
        showMessage(request, response, result.isSuccess() ? "入库成功" : "入库失败",
                result.getMessage(), "/purchase/list");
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

    /**
     * 字符串数组转 BigDecimal 数组
     */
    private BigDecimal[] parseDecimalArray(String[] values) {
        if (values == null) {
            return new BigDecimal[0];
        }
        BigDecimal[] result = new BigDecimal[values.length];
        for (int i = 0; i < values.length; i++) {
            String value = values[i] == null ? "" : values[i].trim();
            if (value.isEmpty()) {
                result[i] = null;
            } else {
                try {
                    result[i] = new BigDecimal(value);
                } catch (NumberFormatException e) {
                    result[i] = null;
                }
            }
        }
        return result;
    }
}
