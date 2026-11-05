package com.office.dao;

import com.office.entity.ApplyItem;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 申请明细 DAO：t_apply_item
 */
public class ApplyItemDao extends BaseDao {

    private static final String BASE_SQL =
            "SELECT i.*, g.unit AS unit, g.is_valuable AS is_valuable, g.need_return AS need_return"
                    + " FROM t_apply_item i"
                    + " LEFT JOIN t_goods g ON i.goods_id = g.id";

    /**
     * 按申请单ID查询明细
     */
    public List<ApplyItem> findByApplyId(Integer applyId) throws SQLException {
        String sql = BASE_SQL + " WHERE i.apply_id = ? ORDER BY i.id";
        return queryBeanList(ApplyItem.class, sql, applyId);
    }

    /**
     * 批量插入明细（事务中调用）
     */
    public int batchInsertItems(List<ApplyItem> items) throws SQLException {
        String sql = "INSERT INTO t_apply_item(apply_id, goods_id, goods_name, price, num, amount,"
                + " return_num) VALUES(?,?,?,?,?,?,?)";
        List<Object[]> paramList = new ArrayList<>();
        for (ApplyItem item : items) {
            paramList.add(new Object[]{item.getApplyId(), item.getGoodsId(), item.getGoodsName(),
                    item.getPrice(), item.getNum(), item.getAmount(),
                    item.getReturnNum() == null ? 0 : item.getReturnNum()});
        }
        return batchInsert(sql, paramList.toArray(new Object[0][])).length;
    }

    /**
     * 归还时累加明细已归还数量
     */
    public int addReturnNum(Integer itemId, Integer returnNum) throws SQLException {
        String sql = "UPDATE t_apply_item SET return_num = return_num + ? WHERE id = ?"
                + " AND return_num + ? <= num";
        return update(sql, returnNum, itemId, returnNum);
    }

    /**
     * 统计申请单中贵重物品明细数量，大于 0 表示需要采购管理员二次审批
     */
    public long countValuableByApplyId(Integer applyId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_apply_item i JOIN t_goods g ON i.goods_id = g.id"
                + " WHERE i.apply_id = ? AND g.is_valuable = 1";
        return queryCount(sql, applyId);
    }

    /**
     * 统计申请单中未全部归还的借用明细数量，为 0 表示可标记为已归还
     */
    public long countUnreturnByApplyId(Integer applyId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_apply_item WHERE apply_id = ? AND return_num < num";
        return queryCount(sql, applyId);
    }

    /**
     * 删除申请单下所有明细
     */
    public int deleteByApplyId(Integer applyId) throws SQLException {
        String sql = "DELETE FROM t_apply_item WHERE apply_id = ?";
        return update(sql, applyId);
    }
}
