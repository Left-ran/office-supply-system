package com.office.service;

import com.office.dao.GoodsDao;
import com.office.dao.StockDao;
import com.office.entity.Goods;
import com.office.entity.Stock;
import com.office.entity.User;
import com.office.util.Constants;
import com.office.util.DBUtil;
import com.office.util.PageUtil;
import com.office.util.ResultInfo;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * 库存管理 Service（【精简改造】）
 * <p>
 * 【改动说明】
 * 1. 保留：库存分页查询、库存信息展示、安全库存预警统计
 * 2. 新增：物品入库 manualInbound()，手工登记物品入库并事务增加库存
 * 3. 删除：安全库存阈值修改入口（精简后不再提供该维护功能）
 */
public class StockService {

    private final StockDao stockDao = new StockDao();
    private final GoodsDao goodsDao = new GoodsDao();
    private final LogService logService = new LogService();

    /**
     * 分页查询库存（onlyWarning=true 时只查低于安全库存的记录）
     */
    public PageUtil<Stock> page(Integer pageNum, Integer pageSize, String keyword, boolean onlyWarning) {
        PageUtil<Stock> page = new PageUtil<>(pageNum, pageSize);
        page.setKeyword(keyword);
        try {
            page.setTotalCount((int) stockDao.count(keyword, onlyWarning));
            page.fixPageNum();
            page.setList(stockDao.findPage(keyword, onlyWarning,
                    page.getStartIndex(), page.getPageSize()));
        } catch (SQLException e) {
            e.printStackTrace();
            page.setList(Collections.emptyList());
        }
        return page;
    }

    /**
     * 全部库存（供入库页下拉选择物品）
     */
    public List<Stock> findAll() {
        try {
            return stockDao.findAll();
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /**
     * 按物品查询库存
     */
    public Stock findByGoodsId(Integer goodsId) {
        try {
            return stockDao.findByGoodsId(goodsId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 【新增】物品入库（事务增加库存）
     * 1. 校验物品存在、数量合法
     * 2. 事务内增加 t_stock 库存；若该物品尚无库存记录则自动补建
     *
     * @param goodsId  物品ID
     * @param num      入库数量
     * @param remark   入库备注（写入操作日志）
     * @param operator 操作人（仓库管理员）
     */
    public ResultInfo<Void> manualInbound(Integer goodsId, Integer num, String remark, User operator) {
        if (goodsId == null) {
            return ResultInfo.fail("请选择入库物品");
        }
        if (num == null || num <= 0) {
            return ResultInfo.fail("入库数量必须大于 0");
        }
        if (operator == null) {
            return ResultInfo.fail("请先登录");
        }
        try {
            Goods goods = goodsDao.findById(goodsId);
            if (goods == null) {
                return ResultInfo.fail("物品不存在");
            }

            DBUtil.beginTransaction();
            try {
                int updated = stockDao.increase(goodsId, num);
                if (updated == 0) {
                    // 尚无库存记录时补建一条（安全库存默认 10）
                    stockDao.insert(goodsId, num, 10);
                }
                DBUtil.commitTransaction();

                logService.record(operator.getId(), operator.getRealName(), Constants.LOG_MODULE_STOCK,
                        "物品【" + goods.getGoodsName() + "】入库 " + num + " " + goods.getUnit()
                                + (remark == null ? "" : "，备注：" + remark), null);
                return ResultInfo.ok("入库成功，库存已增加 " + num + " " + goods.getUnit());
            } catch (SQLException ex) {
                DBUtil.rollbackTransaction();
                throw ex;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return ResultInfo.fail("入库失败：" + e.getMessage());
        }
    }

    /**
     * 库存预警数量（首页看板）
     */
    public long countWarning() {
        try {
            return stockDao.countWarning();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0L;
        }
    }

    /**
     * 库存种类数（首页看板）
     */
    public long countAll() {
        try {
            return stockDao.count(null, false);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0L;
        }
    }
}

