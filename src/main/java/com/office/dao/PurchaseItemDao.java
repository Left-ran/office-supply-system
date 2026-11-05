package com.office.dao;

import com.office.entity.PurchaseItem;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 采购单明细 DAO：t_purchase_item
 */
public class PurchaseItemDao extends BaseDao {

    private static final String BASE_SQL =
            "SELECT i.*, g.unit AS unit FROM t_purchase_item i"
                    + " LEFT JOIN t_goods g ON i.goods_id = g.id";

    /**
     * 按采购单ID查询明细
     */
    public List<PurchaseItem> findByOrderId(Integer orderId) throws SQLException {
        String sql = BASE_SQL + " WHERE i.order_id = ? ORDER BY i.id";
        return queryBeanList(PurchaseItem.class, sql, orderId);
    }

    /**
     * 批量插入明细（事务中调用）
     */
    public int batchInsertItems(List<PurchaseItem> items) throws SQLException {
        String sql = "INSERT INTO t_purchase_item(order_id, goods_id, goods_name, price, num, amount)"
                + " VALUES(?,?,?,?,?,?)";
        List<Object[]> paramList = new ArrayList<>();
        for (PurchaseItem item : items) {
            paramList.add(new Object[]{item.getOrderId(), item.getGoodsId(), item.getGoodsName(),
                    item.getPrice(), item.getNum(), item.getAmount()});
        }
        return batchInsert(sql, paramList.toArray(new Object[0][])).length;
    }

    /**
     * 删除采购单下所有明细
     */
    public int deleteByOrderId(Integer orderId) throws SQLException {
        String sql = "DELETE FROM t_purchase_item WHERE order_id = ?";
        return update(sql, orderId);
    }
}
