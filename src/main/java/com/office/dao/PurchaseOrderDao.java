package com.office.dao;

import com.office.entity.PurchaseOrder;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 采购单主表 DAO：t_purchase_order
 */
public class PurchaseOrderDao extends BaseDao {

    private static final String BASE_SQL =
            "SELECT o.*, s.supplier_name AS supplier_name, u1.real_name AS apply_user_name,"
                    + " u2.real_name AS audit_user_name"
                    + " FROM t_purchase_order o"
                    + " LEFT JOIN t_supplier s ON o.supplier_id = s.id"
                    + " LEFT JOIN t_user u1 ON o.apply_user_id = u1.id"
                    + " LEFT JOIN t_user u2 ON o.audit_user_id = u2.id";

    /**
     * 分页查询采购单
     *
     * @param keyword   单号/供应商名称关键字
     * @param status    状态过滤，null 表示全部
     * @param applyUser 制单人过滤（采购管理员只能看自己制单的？此处按需传 null 表示全部）
     */
    public List<PurchaseOrder> findPage(String keyword, Integer status, Integer applyUser,
                                        int startIndex, int pageSize) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SQL).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (o.order_no LIKE ? OR s.supplier_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (status != null) {
            sql.append(" AND o.status = ?");
            params.add(status);
        }
        if (applyUser != null && applyUser > 0) {
            sql.append(" AND o.apply_user_id = ?");
            params.add(applyUser);
        }
        sql.append(" ORDER BY o.id DESC LIMIT ?,?");
        params.add(startIndex);
        params.add(pageSize);
        return queryBeanList(PurchaseOrder.class, sql.toString(), params.toArray());
    }

    public long count(String keyword, Integer status, Integer applyUser) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM t_purchase_order o"
                + " LEFT JOIN t_supplier s ON o.supplier_id = s.id WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (o.order_no LIKE ? OR s.supplier_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (status != null) {
            sql.append(" AND o.status = ?");
            params.add(status);
        }
        if (applyUser != null && applyUser > 0) {
            sql.append(" AND o.apply_user_id = ?");
            params.add(applyUser);
        }
        return queryCount(sql.toString(), params.toArray());
    }

    public PurchaseOrder findById(Integer id) throws SQLException {
        String sql = BASE_SQL + " WHERE o.id = ?";
        return queryBean(PurchaseOrder.class, sql, id);
    }

    /**
     * 插入采购单主表，返回自增主键
     */
    public int insert(PurchaseOrder order) throws SQLException {
        String sql = "INSERT INTO t_purchase_order(order_no, supplier_id, apply_user_id, total_amount,"
                + " status, remark) VALUES(?,?,?,?,?,?)";
        return insertReturnKey(sql, order.getOrderNo(), order.getSupplierId(), order.getApplyUserId(),
                order.getTotalAmount(), order.getStatus(), order.getRemark());
    }

    /**
     * 审批采购单：更新状态、审批人、审批时间与意见
     */
    public int updateAudit(Integer id, Integer status, Integer auditUserId,
                           String auditRemark) throws SQLException {
        String sql = "UPDATE t_purchase_order SET status=?, audit_user_id=?, audit_time=NOW(),"
                + " audit_remark=? WHERE id=? AND status=0";
        return update(sql, status, auditUserId, auditRemark, id);
    }

    /**
     * 【精简改造】采购入库：更新状态为已入库并记录入库时间
     * 原条件为 WHERE status=1（审批通过待入库）；
     * 精简后采购单新建即为 status=0 待入库，故条件改为 status=0
     */
    public int updateIn(Integer id) throws SQLException {
        String sql = "UPDATE t_purchase_order SET status=3, in_time=NOW() WHERE id=? AND status=0";
        return update(sql, id);
    }


    public int deleteById(Integer id) throws SQLException {
        String sql = "DELETE FROM t_purchase_order WHERE id = ?";
        return update(sql, id);
    }

    /**
     * 按状态统计采购单数量（首页看板）
     */
    public long countByStatus(Integer status) throws SQLException {
        if (status == null) {
            return queryCount("SELECT COUNT(*) FROM t_purchase_order");
        }
        return queryCount("SELECT COUNT(*) FROM t_purchase_order WHERE status = ?", status);
    }
}
