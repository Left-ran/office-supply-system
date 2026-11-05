package com.office.dao;

import com.office.entity.Stock;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 库存台账 DAO：t_stock
 * 出入库的数量增减统一由本 DAO 的 increase/decrease 完成（在 Service 事务中调用）
 */
public class StockDao extends BaseDao {

    private static final String BASE_SQL =
            "SELECT s.*, g.goods_no AS goods_no, g.goods_name AS goods_name, g.unit AS unit,"
                    + " g.price AS price, t.type_name AS type_name"
                    + " FROM t_stock s"
                    + " JOIN t_goods g ON s.goods_id = g.id"
                    + " LEFT JOIN t_goods_type t ON g.type_id = t.id";

    /**
     * 分页查询库存（关键字匹配物品编号/名称，onlyWarning 为 true 时只查预警数据）
     */
    public List<Stock> findPage(String keyword, boolean onlyWarning, int startIndex, int pageSize)
            throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SQL).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (g.goods_no LIKE ? OR g.goods_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (onlyWarning) {
            sql.append(" AND s.stock_num < s.safe_stock");
        }
        sql.append(" ORDER BY s.goods_id LIMIT ?,?");
        params.add(startIndex);
        params.add(pageSize);
        return queryBeanList(Stock.class, sql.toString(), params.toArray());
    }

    public long count(String keyword, boolean onlyWarning) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM t_stock s JOIN t_goods g ON s.goods_id = g.id WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (g.goods_no LIKE ? OR g.goods_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (onlyWarning) {
            sql.append(" AND s.stock_num < s.safe_stock");
        }
        return queryCount(sql.toString(), params.toArray());
    }

    /**
     * 全部库存（导出报表 / 首页统计用）
     */
    public List<Stock> findAll() throws SQLException {
        String sql = BASE_SQL + " ORDER BY s.goods_id";
        return queryBeanList(Stock.class, sql);
    }

    /**
     * 按物品ID查询库存
     */
    public Stock findByGoodsId(Integer goodsId) throws SQLException {
        String sql = BASE_SQL + " WHERE s.goods_id = ?";
        return queryBean(Stock.class, sql, goodsId);
    }

    /**
     * 加锁查询库存（出库时防止并发超卖），必须在事务中调用
     */
    public Stock findByGoodsIdForUpdate(Integer goodsId) throws SQLException {
        String sql = "SELECT * FROM t_stock WHERE goods_id = ? FOR UPDATE";
        return queryBean(Stock.class, sql, goodsId);
    }

    /**
     * 新增库存记录（物品新增时同步建立台账）
     */
    public int insert(Integer goodsId, Integer stockNum, Integer safeStock) throws SQLException {
        String sql = "INSERT INTO t_stock(goods_id, stock_num, safe_stock) VALUES(?,?,?)";
        return update(sql, goodsId, stockNum, safeStock);
    }

    /**
     * 修改安全库存阈值
     */
    public int updateSafeStock(Integer goodsId, Integer safeStock) throws SQLException {
        String sql = "UPDATE t_stock SET safe_stock = ? WHERE goods_id = ?";
        return update(sql, safeStock, goodsId);
    }

    /**
     * 入库：增加库存
     */
    public int increase(Integer goodsId, Integer num) throws SQLException {
        String sql = "UPDATE t_stock SET stock_num = stock_num + ? WHERE goods_id = ?";
        return update(sql, num, goodsId);
    }

    /**
     * 出库/报废：扣减库存
     * SQL 中带 stock_num >= ? 条件，若库存不足则返回 0 行，
     * Service 层据此判断并回滚事务，从数据库层面兜底防超卖
     */
    public int decrease(Integer goodsId, Integer num) throws SQLException {
        String sql = "UPDATE t_stock SET stock_num = stock_num - ? WHERE goods_id = ? AND stock_num >= ?";
        return update(sql, num, goodsId, num);
    }

    /**
     * 删除库存记录（物品删除时清理）
     */
    public int deleteByGoodsId(Integer goodsId) throws SQLException {
        String sql = "DELETE FROM t_stock WHERE goods_id = ?";
        return update(sql, goodsId);
    }

    /**
     * 库存预警数量统计（首页看板）
     */
    public long countWarning() throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_stock WHERE stock_num < safe_stock";
        return queryCount(sql);
    }
}
