package com.office.servlet;

import com.office.dao.GoodsDao;
import com.office.entity.Stock;
import com.office.entity.User;
import com.office.service.StockService;
import com.office.util.PageUtil;
import com.office.util.ResultInfo;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

/**
 * 库存管理控制器（【精简改造】）
 * <p>
 * 【改动说明】
 * 1. 删除安全库存设置方法 safeStock()（精简后不再提供该维护入口）
 * 2. 新增物品入库入口：/stock/toInbound（入库表单）+ /stock/inbound（提交入库）
 * 3. 保留：库存信息查询展示、安全库存预警筛选
 * <p>
 * /stock/list      库存信息查询展示
 * /stock/warning   只看低于安全库存的记录
 * /stock/toInbound 物品入库表单
 * /stock/inbound   提交物品入库（事务增加库存）
 */
@WebServlet("/stock/*")
public class StockServlet extends BaseServlet {

    private final StockService stockService = new StockService();
    /**
     * 【改动】直接使用 DAO 获取物品下拉数据
     */
    private final GoodsDao goodsDao = new GoodsDao();

    /**
     * 库存信息查询展示
     */
    protected void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = getString(request, "keyword");
        PageUtil<Stock> page = stockService.page(getPageNum(request), getPageSize(request),
                keyword, false);

        request.setAttribute("pageUrl", "/stock/list");
        request.setAttribute("queryString", "&keyword=" + (keyword == null ? "" : keyword));
        request.setAttribute("keyword", keyword);
        request.setAttribute("warningOnly", false);
        putPage(request, page);
        forward(request, response, "/WEB-INF/views/stock/stockList.jsp");
    }

    /**
     * 安全库存预警列表（只显示 stock_num < safe_stock）
     */
    protected void warning(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = getString(request, "keyword");
        PageUtil<Stock> page = stockService.page(getPageNum(request), getPageSize(request),
                keyword, true);

        request.setAttribute("pageUrl", "/stock/warning");
        request.setAttribute("queryString", "&keyword=" + (keyword == null ? "" : keyword));
        request.setAttribute("keyword", keyword);
        request.setAttribute("warningOnly", true);
        putPage(request, page);
        forward(request, response, "/WEB-INF/views/stock/stockList.jsp");
    }

    /**
     * 【新增】物品入库表单页
     */
    protected void toInbound(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("goodsList", goodsDao.findAllEnabled());
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("goodsList", Collections.emptyList());
        }
        forward(request, response, "/WEB-INF/views/stock/inboundForm.jsp");
    }

    /**
     * 【新增】提交物品入库（事务增加库存）
     */
    protected void inbound(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User operator = getLoginUser(request);
        Integer goodsId = getInteger(request, "goodsId");
        Integer num = getInteger(request, "num");
        String remark = getString(request, "remark");

        ResultInfo<Void> result = stockService.manualInbound(goodsId, num, remark, operator);
        showMessage(request, response, result.isSuccess() ? "入库成功" : "入库失败",
                result.getMessage(), "/stock/list");
    }
}
