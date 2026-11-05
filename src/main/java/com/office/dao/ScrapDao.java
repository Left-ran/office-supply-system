package com.office.dao;

import com.office.entity.Scrap;

import java.sql.SQLException;
import java.util.List;

/**
 * 物品报废登记 DAO：t_scrap
 */
public class ScrapDao extends BaseDao {

    private static final String BASE_SQL =
            "SELECT s.*, u.real_name AS scrap_user_name FROM t_scrap s"
                    + " LEFT JOIN t_user u ON s.scrap_user_id = u.id";

    public List<Scrap> findPage(String keyword, int startIndex, int pageSize) throws SQLException {
        String sql = BASE_SQL + " WHERE s.scrap_no LIKE ? OR s.goods_name LIKE ?"
                + " ORDER BY s.id DESC LIMIT ?,?";
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        return queryBeanList(Scrap.class, sql, like, like, startIndex, pageSize);
    }

    public long count(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_scrap WHERE scrap_no LIKE ? OR goods_name LIKE ?";
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        return queryCount(sql, like, like);
    }

    public Scrap findById(Integer id) throws SQLException {
        String sql = BASE_SQL + " WHERE s.id = ?";
        return queryBean(Scrap.class, sql, id);
    }

    public int insert(Scrap scrap) throws SQLException {
        String sql = "INSERT INTO t_scrap(scrap_no, goods_id, goods_name, num, reason, scrap_user_id)"
                + " VALUES(?,?,?,?,?,?)";
        return update(sql, scrap.getScrapNo(), scrap.getGoodsId(), scrap.getGoodsName(), scrap.getNum(),
                scrap.getReason(), scrap.getScrapUserId());
    }
}
