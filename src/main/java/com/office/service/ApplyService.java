package com.office.service;

import com.office.dao.ApplyDao;
import com.office.dao.ApplyItemDao;
import com.office.dao.GoodsDao;
import com.office.dao.StockDao;
import com.office.entity.Apply;
import com.office.entity.ApplyItem;
import com.office.entity.Goods;
import com.office.entity.Stock;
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
 * 领用管理 + 审批管理 Service（【精简改造】）
 * <p>
 * 【改动说明】
 * 1. 原多级审批（部门主管 → 采购管理员二次审批 → 仓库出库 → 归还）已精简为单级审批：
 * 员工提交申请 = 待审批(0) → 管理人员同意则事务内扣减库存并置为已通过(1) / 驳回置为已驳回(2)
 * 2. 删除采购管理员二次审批 purchAudit()、仓库出库 outbound()、借用归还 returnGoods()
 * 3. 删除借用类型与应用归还相关依赖（ReturnRecordDao、APPLY_TYPE_BORROW）
 * 4. 审批同意时直接在事务中扣减库存，因此不再单独保留“出库”环节
 */
public class ApplyService {

    private final ApplyDao applyDao = new ApplyDao();
    private final ApplyItemDao itemDao = new ApplyItemDao();
    private final GoodsDao goodsDao = new GoodsDao();
    private final StockDao stockDao = new StockDao();
    private final LogService logService = new LogService();

    /**
     * 分页查询申请单
     *
     * @param applyUser 申请人过滤（普通员工只能看自己提交的）
     * @param deptId    部门过滤（部门主管只看本部门）
     */
    public PageUtil<Apply> page(Integer pageNum, Integer pageSize, String keyword,
                                Integer status, Integer applyUser, Integer deptId) {
        PageUtil<Apply> page = new PageUtil<>(pageNum, pageSize);
        page.setKeyword(keyword);
        try {
            page.setTotalCount((int) applyDao.count(keyword, status, applyUser, deptId));
            page.fixPageNum();
            page.setList(applyDao.findPage(keyword, status, applyUser, deptId,
                    page.getStartIndex(), page.getPageSize()));
        } catch (SQLException e) {
            e.printStackTrace();
            page.setList(Collections.emptyList());
        }
        return page;
    }

    /**
     * 查询申请单详情（含明细）
     */
    public Apply findDetail(Integer id) {
        try {
            Apply apply = applyDao.findById(id);
            if (apply != null) {
                apply.setItemList(itemDao.findByApplyId(id));
            }
            return apply;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 员工提交领用申请
     * 事务：插入申请单主表 -> 回填主键 -> 批量插入明细
     *
     * @param apply    申请单主信息（申请事由）
     * @param goodsIds 物品ID数组
     * @param nums     数量数组
     * @param operator 申请人
     */
    public ResultInfo<String> submit(Apply apply, Integer[] goodsIds, Integer[] nums, User operator) {
        if (operator == null) {
            return ResultInfo.fail("请先登录");
        }
        if (operator.getDeptId() == null) {
            return ResultInfo.fail("当前用户未分配部门，无法提交申请");
        }
        if (goodsIds == null || goodsIds.length == 0) {
            return ResultInfo.fail("请至少添加一条申请明细");
        }
        try {
            // 组装明细并计算合计金额
            List<ApplyItem> items = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;
            for (int i = 0; i < goodsIds.length; i++) {
                if (goodsIds[i] == null || nums[i] == null || nums[i] <= 0) {
                    return ResultInfo.fail("第 " + (i + 1) + " 行明细不完整，数量必须大于 0");
                }
                Goods goods = goodsDao.findById(goodsIds[i]);
                if (goods == null) {
                    return ResultInfo.fail("第 " + (i + 1) + " 行明细的物品不存在");
                }
                BigDecimal price = goods.getPrice() == null ? BigDecimal.ZERO : goods.getPrice();
                ApplyItem item = new ApplyItem();
                item.setGoodsId(goods.getId());
                item.setGoodsName(goods.getGoodsName());
                item.setPrice(price);
                item.setNum(nums[i]);
                item.setAmount(price.multiply(new BigDecimal(nums[i])));
                item.setReturnNum(0);
                total = total.add(item.getAmount());
                items.add(item);
            }

            apply.setApplyNo(UUIDUtil.applyNo());
            apply.setApplyUserId(operator.getId());
            apply.setDeptId(operator.getDeptId());
            apply.setTotalAmount(total);
            // 【改动】提交后即为“待审批”状态
            apply.setStatus(Constants.APPLY_PENDING);
            // 【改动】精简后仅保留领用类型
            apply.setApplyType(Constants.APPLY_TYPE_USE);

            DBUtil.beginTransaction();
            try {
                int applyId = applyDao.insert(apply);
                for (ApplyItem item : items) {
                    item.setApplyId(applyId);
                }
                itemDao.batchInsertItems(items);
                DBUtil.commitTransaction();

                logService.record(operator.getId(), operator.getRealName(), Constants.LOG_MODULE_APPLY,
                        "提交领用申请 " + apply.getApplyNo() + "，合计金额 " + total, null);
                return ResultInfo.ok("领用申请提交成功，单号：" + apply.getApplyNo(), apply.getApplyNo());
            } catch (SQLException ex) {
                DBUtil.rollbackTransaction();
                throw ex;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return ResultInfo.fail("提交申请失败：" + e.getMessage());
        }
    }

    /**
     * 【改动】审批领用申请（同意 / 驳回）——合并原部门审批 + 出库环节
     * <p>
     * 同意：事务内逐条校验并扣减库存（库存不足则整单回滚），申请单状态置为已通过
     * 驳回：仅更新状态为已驳回，库存不变
     *
     * @param auditResult Constants.AUDIT_PASS 同意 / Constants.AUDIT_REJECT 驳回
     */
    public ResultInfo<Void> audit(Integer applyId, int auditResult, String remark, User operator) {
        if (operator == null) {
            return ResultInfo.fail("请先登录");
        }
        try {
            Apply apply = applyDao.findById(applyId);
            if (apply == null) {
                return ResultInfo.fail("申请单不存在");
            }
            if (apply.getStatus() != Constants.APPLY_PENDING) {
                return ResultInfo.fail("该申请单已处理，不能重复审批");
            }

            // ---------- 驳回：只改状态 ----------
            if (auditResult == Constants.AUDIT_REJECT) {
                int rows = applyDao.updateAudit(applyId, Constants.APPLY_REJECTED,
                        operator.getId(), remark);
                if (rows == 0) {
                    return ResultInfo.fail("审批失败，申请单状态已变更");
                }
                logService.record(operator.getId(), operator.getRealName(), Constants.LOG_MODULE_AUDIT,
                        "驳回领用申请 " + apply.getApplyNo() + "，意见：" + (remark == null ? "" : remark), null);
                return ResultInfo.ok("已驳回该领用申请");
            }

            // ---------- 同意：事务内扣减库存 ----------
            List<ApplyItem> items = itemDao.findByApplyId(applyId);
            if (items.isEmpty()) {
                return ResultInfo.fail("申请单没有明细，无法审批");
            }

            DBUtil.beginTransaction();
            try {
                for (ApplyItem item : items) {
                    // 锁定库存行并校验数量
                    Stock stock = stockDao.findByGoodsIdForUpdate(item.getGoodsId());
                    if (stock == null) {
                        DBUtil.rollbackTransaction();
                        return ResultInfo.fail("物品【" + item.getGoodsName() + "】没有库存记录，无法通过审批");
                    }
                    if (stock.getStockNum() < item.getNum()) {
                        DBUtil.rollbackTransaction();
                        return ResultInfo.fail("物品【" + item.getGoodsName() + "】库存不足，当前库存 "
                                + stock.getStockNum() + "，申请数量 " + item.getNum() + "，无法通过审批");
                    }
                    int updated = stockDao.decrease(item.getGoodsId(), item.getNum());
                    if (updated == 0) {
                        DBUtil.rollbackTransaction();
                        return ResultInfo.fail("物品【" + item.getGoodsName() + "】库存扣减失败，请重试");
                    }
                }
                int rows = applyDao.updateAudit(applyId, Constants.APPLY_APPROVED,
                        operator.getId(), remark);
                if (rows == 0) {
                    DBUtil.rollbackTransaction();
                    return ResultInfo.fail("审批失败，申请单状态已变更");
                }
                DBUtil.commitTransaction();

                logService.record(operator.getId(), operator.getRealName(), Constants.LOG_MODULE_AUDIT,
                        "同意领用申请 " + apply.getApplyNo() + "，已扣减库存，意见："
                                + (remark == null ? "" : remark), null);
                return ResultInfo.ok("审批通过，库存已扣减");
            } catch (SQLException ex) {
                DBUtil.rollbackTransaction();
                throw ex;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return ResultInfo.fail("审批失败：" + e.getMessage());
        }
    }

    /**
     * 待审批数量（首页看板 / 审批管理）
     *
     * @param deptId 部门主管只看本部门，其他角色传 null 查看全部
     */
    public long countPending(Integer deptId) {
        try {
            if (deptId != null && deptId > 0) {
                return applyDao.countByStatusAndDept(Constants.APPLY_PENDING, deptId);
            }
            return applyDao.countByStatus(Constants.APPLY_PENDING);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0L;
        }
    }

    /**
     * 我的申请数量（普通员工首页看板）
     */
    public long countMine(Integer userId) {
        try {
            return applyDao.count(null, null, userId, null);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0L;
        }
    }
}
