package com.office.service;

import com.office.dao.GoodsDao;
import com.office.dao.PurchaseItemDao;
import com.office.dao.PurchaseOrderDao;
import com.office.dao.StockDao;
import com.office.entity.Goods;
import com.office.entity.PurchaseItem;
import com.office.entity.PurchaseOrder;
import com.office.entity.User;
import com.office.util.Constants;
import com.office.util.DBUtil;
import com.office.util.PageUtil;
import com.office.util.ResultInfo;
import com.office.util.UUIDUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 采购管理 Service
 * <p>
 * 业务流程：
 * 1. 采购管理员提交采购单（主表 + 明细，状态 0 待审批）
 * 2. 系统管理员审批采购单：通过 -> 1（待到货），驳回 -> 2
 * 3. 审批通过后到货，仓库管理员执行入库：
 * 事务内状态 1 -> 3 已入库，并逐条明细增加 t_stock 库存
 */
public class PurchaseService {

    private final PurchaseOrderDao orderDao = new PurchaseOrderDao();
    private final PurchaseItemDao itemDao = new PurchaseItemDao();
    private final StockDao stockDao = new StockDao();
    private final GoodsDao goodsDao = new GoodsDao();
    private final LogService logService = new LogService();

    /**
     * 分页查询采购单
     */
    public PageUtil<PurchaseOrder> page(Integer pageNum, Integer pageSize, String keyword,
                                        Integer status, Integer applyUser) {
        PageUtil<PurchaseOrder> page = new PageUtil<>(pageNum, pageSize);
        page.setKeyword(keyword);
        try {
            page.setTotalCount((int) orderDao.count(keyword, status, applyUser));
            page.fixPageNum();
            page.setList(orderDao.findPage(keyword, status, applyUser,
                    page.getStartIndex(), page.getPageSize()));
        } catch (SQLException e) {
            e.printStackTrace();
            page.setList(Collections.emptyList());
        }
        return page;
    }

    /**
     * 查询采购单详情（含明细）
     */
    public PurchaseOrder findDetail(Integer id) {
        try {
            PurchaseOrder order = orderDao.findById(id);
            if (order != null) {
                order.setItemList(itemDao.findByOrderId(id));
            }
            return order;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 提交采购单（事务：主表 + 批量明细）
     *
     * @param order    采购单主信息（供应商、备注等）
     * @param goodsIds 明细物品ID数组
     * @param nums     明细数量数组
     * @param prices   明细单价数组（为空时取物品基础单价）
     * @param operator 操作人（采购管理员）
     */
    public ResultInfo<String> submit(PurchaseOrder order, Integer[] goodsIds, Integer[] nums,
                                     BigDecimal[] prices, User operator) {
        if (order.getSupplierId() == null) {
            return ResultInfo.fail("请选择供应商");
        }
        if (goodsIds == null || goodsIds.length == 0) {
            return ResultInfo.fail("请至少添加一条采购明细");
        }
        try {
            // 组装明细并计算总金额
            List<PurchaseItem> items = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;
            for (int i = 0; i < goodsIds.length; i++) {
                if (goodsIds[i] == null || nums[i] == null || nums[i] <= 0) {
                    return ResultInfo.fail("第 " + (i + 1) + " 行明细不完整，数量必须大于 0");
                }
                Goods goods = goodsDao.findById(goodsIds[i]);
                if (goods == null) {
                    return ResultInfo.fail("第 " + (i + 1) + " 行明细的物品不存在");
                }
                BigDecimal price = (prices != null && prices.length > i && prices[i] != null)
                        ? prices[i] : goods.getPrice();
                PurchaseItem item = new PurchaseItem();
                item.setGoodsId(goods.getId());
                item.setGoodsName(goods.getGoodsName());
                item.setPrice(price);
                item.setNum(nums[i]);
                item.setAmount(price.multiply(new BigDecimal(nums[i])));
                total = total.add(item.getAmount());
                items.add(item);
            }

            order.setOrderNo(UUIDUtil.purchaseNo());
            order.setApplyUserId(operator.getId());
            order.setTotalAmount(total);
            // 【改动】精简后取消采购审批环节，新建采购单即为“待入库”状态，等待仓库入库
            order.setStatus(Constants.PURCHASE_PENDING_IN);


            DBUtil.beginTransaction();
            try {
                int orderId = orderDao.insert(order);
                for (PurchaseItem item : items) {
                    item.setOrderId(orderId);
                }
                itemDao.batchInsertItems(items);
                DBUtil.commitTransaction();

                logService.record(operator.getId(), operator.getRealName(), Constants.LOG_MODULE_PURCHASE,
                        "提交采购单 " + order.getOrderNo() + "，总金额 " + total, null);
                return ResultInfo.ok("采购单提交成功，单号：" + order.getOrderNo(), order.getOrderNo());
            } catch (SQLException ex) {
                DBUtil.rollbackTransaction();
                throw ex;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return ResultInfo.fail("提交采购单失败：" + e.getMessage());
        }
    }

    /**
     * 【改动】采购入库（仓库管理员）：事务增加库存
     * 精简后采购单新建即为“待入库”(0)，故此处校验状态为 0
     * 1. 状态更新为已入库（带状态条件，防重复入库）
     * 2. 逐条明细增加 t_stock 库存
     */
    public ResultInfo<Void> inbound(Integer orderId, User operator) {
        try {
            PurchaseOrder order = orderDao.findById(orderId);
            if (order == null) {
                return ResultInfo.fail("采购单不存在");
            }
            if (order.getStatus() != Constants.PURCHASE_PENDING_IN) {
                return ResultInfo.fail("该采购单已入库，不能重复入库");
            }
            List<PurchaseItem> items = itemDao.findByOrderId(orderId);
            if (items.isEmpty()) {
                return ResultInfo.fail("采购单没有明细，无法入库");
            }

            DBUtil.beginTransaction();
            try {
                // 先更新单据状态（带 status=0 条件，避免并发重复入库）
                int rows = orderDao.updateIn(orderId);
                if (rows == 0) {
                    DBUtil.rollbackTransaction();
                    return ResultInfo.fail("入库失败，采购单状态已变更");
                }
                // 逐条明细增加库存
                for (PurchaseItem item : items) {
                    int updated = stockDao.increase(item.getGoodsId(), item.getNum());
                    if (updated == 0) {
                        // 库存记录不存在时补建
                        stockDao.insert(item.getGoodsId(), item.getNum(), 10);
                    }
                }
                DBUtil.commitTransaction();

                logService.record(operator.getId(), operator.getRealName(), Constants.LOG_MODULE_STOCK,
                        "采购单 " + order.getOrderNo() + " 入库成功，共 " + items.size() + " 种物品", null);
                return ResultInfo.ok("采购入库成功，库存已增加");
            } catch (SQLException ex) {
                DBUtil.rollbackTransaction();
                throw ex;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return ResultInfo.fail("采购入库失败：" + e.getMessage());
        }
    }

    /**
     * 待入库采购单数量（首页看板 / 库存管理）
     */
    public long countPendingInbound() {
        try {
            return orderDao.countByStatus(Constants.PURCHASE_PENDING_IN);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0L;
        }
    }
}
