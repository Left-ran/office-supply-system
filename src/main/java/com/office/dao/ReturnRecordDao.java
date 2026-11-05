package com.office.dao;

import com.office.entity.ReturnRecord;

import java.sql.SQLException;
import java.util.List;

/**
 * 借用归还登记 DAO：t_return_record
 */
public class ReturnRecordDao extends BaseDao {

    private static final String BASE_SQL =
            "SELECT r.*, a.apply_no AS apply_no, u1.real_name AS return_user_name,"
                    + " u2.real_name AS apply_user_name"
                    + " FROM t_return_record r"
                    + " LEFT JOIN t_apply a ON r.apply_id = a.id"
                    + " LEFT JOIN t_user u1 ON r.return_user_id = u1.id"
                    + " LEFT JOIN t_user u2 ON a.apply_user_id = u2.id";

    public List<ReturnRecord> findPage(String keyword, int startIndex, int pageSize)
            throws SQLException {
        String sql = BASE_SQL + " WHERE r.return_no LIKE ? OR r.goods_name LIKE ?"
                + " ORDER BY r.id DESC LIMIT ?,?";
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        return queryBeanList(ReturnRecord.class, sql, like, like, startIndex, pageSize);
    }

    public long count(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_return_record WHERE return_no LIKE ? OR goods_name LIKE ?";
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        return queryCount(sql, like, like);
    }

    /**
     * 按申请单查询归还记录（查看借用单归还情况）
     */
    public List<ReturnRecord> findByApplyId(Integer applyId) throws SQLException {
        String sql = BASE_SQL + " WHERE r.apply_id = ? ORDER BY r.id DESC";
        return queryBeanList(ReturnRecord.class, sql, applyId);
    }

    public int insert(ReturnRecord record) throws SQLException {
        String sql = "INSERT INTO t_return_record(return_no, apply_id, goods_id, goods_name, return_num,"
                + " return_user_id, remark) VALUES(?,?,?,?,?,?,?)";
        return update(sql, record.getReturnNo(), record.getApplyId(), record.getGoodsId(),
                record.getGoodsName(), record.getReturnNum(), record.getReturnUserId(), record.getRemark());
    }
}
