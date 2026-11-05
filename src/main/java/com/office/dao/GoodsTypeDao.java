package com.office.dao;

import com.office.entity.GoodsType;

import java.sql.SQLException;
import java.util.List;

/**
 * 办公用品分类 DAO：t_goods_type
 */
public class GoodsTypeDao extends BaseDao {

    private static final String BASE_SQL =
            "SELECT t.*, p.type_name AS parent_name FROM t_goods_type t"
                    + " LEFT JOIN t_goods_type p ON t.parent_id = p.id";

    /**
     * 所有分类（下拉框使用）
     */
    public List<GoodsType> findAll() throws SQLException {
        String sql = BASE_SQL + " ORDER BY t.sort_no, t.id";
        return queryBeanList(GoodsType.class, sql);
    }

    /**
     * 分页查询分类
     */
    public List<GoodsType> findPage(String keyword, int startIndex, int pageSize) throws SQLException {
        String sql = BASE_SQL + " WHERE t.type_name LIKE ? ORDER BY t.sort_no, t.id LIMIT ?,?";
        return queryBeanList(GoodsType.class, sql, "%" + (keyword == null ? "" : keyword) + "%",
                startIndex, pageSize);
    }

    public long count(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_goods_type WHERE type_name LIKE ?";
        return queryCount(sql, "%" + (keyword == null ? "" : keyword) + "%");
    }

    public GoodsType findById(Integer id) throws SQLException {
        String sql = BASE_SQL + " WHERE t.id = ?";
        return queryBean(GoodsType.class, sql, id);
    }

    public int insert(GoodsType type) throws SQLException {
        String sql = "INSERT INTO t_goods_type(type_name, parent_id, sort_no, remark, status)"
                + " VALUES(?,?,?,?,?)";
        return update(sql, type.getTypeName(), type.getParentId(), type.getSortNo(),
                type.getRemark(), type.getStatus());
    }

    public int updateType(GoodsType type) throws SQLException {
        String sql = "UPDATE t_goods_type SET type_name=?, parent_id=?, sort_no=?, remark=?, status=?"
                + " WHERE id=?";
        return update(sql, type.getTypeName(), type.getParentId(), type.getSortNo(),
                type.getRemark(), type.getStatus(), type.getId());
    }

    public int deleteById(Integer id) throws SQLException {
        String sql = "DELETE FROM t_goods_type WHERE id = ?";
        return update(sql, id);
    }

    /**
     * 统计某分类下物品数量（删除前校验）
     */
    public long countGoodsByType(Integer typeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_goods WHERE type_id = ?";
        return queryCount(sql, typeId);
    }

    /**
     * 统计子分类数量（删除前校验）
     */
    public long countChildren(Integer typeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_goods_type WHERE parent_id = ?";
        return queryCount(sql, typeId);
    }
}
