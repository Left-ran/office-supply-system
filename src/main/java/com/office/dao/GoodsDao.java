package com.office.dao;

import com.office.entity.Goods;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 物品基础信息 DAO：t_goods
 * 列表查询联表取出分类名称与库存信息，便于页面展示库存预警
 */
public class GoodsDao extends BaseDao {

    private static final String BASE_SQL =
            "SELECT g.*, t.type_name AS type_name, s.stock_num AS stock_num, s.safe_stock AS safe_stock"
                    + " FROM t_goods g"
                    + " LEFT JOIN t_goods_type t ON g.type_id = t.id"
                    + " LEFT JOIN t_stock s ON g.id = s.goods_id";

    /**
     * 分页查询物品（关键字匹配编号/名称，可按分类过滤）
     */
    public List<Goods> findPage(String keyword, Integer typeId, int startIndex, int pageSize)
            throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SQL).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (g.goods_no LIKE ? OR g.goods_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (typeId != null && typeId > 0) {
            sql.append(" AND g.type_id = ?");
            params.add(typeId);
        }
        sql.append(" ORDER BY g.id LIMIT ?,?");
        params.add(startIndex);
        params.add(pageSize);
        return queryBeanList(Goods.class, sql.toString(), params.toArray());
    }

    public long count(String keyword, Integer typeId) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM t_goods g WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (g.goods_no LIKE ? OR g.goods_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (typeId != null && typeId > 0) {
            sql.append(" AND g.type_id = ?");
            params.add(typeId);
        }
        return queryCount(sql.toString(), params.toArray());
    }

    /**
     * 所有启用物品（领用申请、采购下单下拉选择使用）
     */
    public List<Goods> findAllEnabled() throws SQLException {
        String sql = BASE_SQL + " WHERE g.status = 1 ORDER BY g.id";
        return queryBeanList(Goods.class, sql);
    }

    public Goods findById(Integer id) throws SQLException {
        String sql = BASE_SQL + " WHERE g.id = ?";
        return queryBean(Goods.class, sql, id);
    }

    /**
     * 新增物品，返回自增主键（供 Service 建立库存台账使用）
     */
    public int insert(Goods goods) throws SQLException {
        String sql = "INSERT INTO t_goods(goods_no, goods_name, type_id, unit, price, is_valuable,"
                + " need_return, remark, status) VALUES(?,?,?,?,?,?,?,?,?)";
        return insertReturnKey(sql, goods.getGoodsNo(), goods.getGoodsName(), goods.getTypeId(),
                goods.getUnit(), goods.getPrice(), goods.getIsValuable(), goods.getNeedReturn(),
                goods.getRemark(), goods.getStatus());
    }

    public int updateGoods(Goods goods) throws SQLException {
        String sql = "UPDATE t_goods SET goods_no=?, goods_name=?, type_id=?, unit=?, price=?,"
                + " is_valuable=?, need_return=?, remark=?, status=? WHERE id=?";
        return update(sql, goods.getGoodsNo(), goods.getGoodsName(), goods.getTypeId(), goods.getUnit(),
                goods.getPrice(), goods.getIsValuable(), goods.getNeedReturn(), goods.getRemark(),
                goods.getStatus(), goods.getId());
    }

    public int deleteById(Integer id) throws SQLException {
        String sql = "DELETE FROM t_goods WHERE id = ?";
        return update(sql, id);
    }

    /**
     * 校验物品编号唯一性
     */
    public long countGoodsNo(String goodsNo, Integer excludeId) throws SQLException {
        if (excludeId != null && excludeId > 0) {
            String sql = "SELECT COUNT(*) FROM t_goods WHERE goods_no = ? AND id <> ?";
            return queryCount(sql, goodsNo, excludeId);
        }
        String sql = "SELECT COUNT(*) FROM t_goods WHERE goods_no = ?";
        return queryCount(sql, goodsNo);
    }

    /**
     * 统计分类下物品数量（删除分类前校验）
     */
    public long countByType(Integer typeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_goods WHERE type_id = ?";
        return queryCount(sql, typeId);
    }
}
