package com.office.dao;

import com.office.entity.Supplier;

import java.sql.SQLException;
import java.util.List;

/**
 * 供应商 DAO：t_supplier
 */
public class SupplierDao extends BaseDao {

    public List<Supplier> findAllEnabled() throws SQLException {
        String sql = "SELECT * FROM t_supplier WHERE status = 1 ORDER BY id";
        return queryBeanList(Supplier.class, sql);
    }

    public List<Supplier> findPage(String keyword, int startIndex, int pageSize) throws SQLException {
        String sql = "SELECT * FROM t_supplier WHERE supplier_name LIKE ? OR contact_name LIKE ?"
                + " ORDER BY id LIMIT ?,?";
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        return queryBeanList(Supplier.class, sql, like, like, startIndex, pageSize);
    }

    public long count(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_supplier WHERE supplier_name LIKE ? OR contact_name LIKE ?";
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        return queryCount(sql, like, like);
    }

    public Supplier findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM t_supplier WHERE id = ?";
        return queryBean(Supplier.class, sql, id);
    }

    public int insert(Supplier supplier) throws SQLException {
        String sql = "INSERT INTO t_supplier(supplier_name, contact_name, phone, address, remark, status)"
                + " VALUES(?,?,?,?,?,?)";
        return update(sql, supplier.getSupplierName(), supplier.getContactName(), supplier.getPhone(),
                supplier.getAddress(), supplier.getRemark(), supplier.getStatus());
    }

    public int updateSupplier(Supplier supplier) throws SQLException {
        String sql = "UPDATE t_supplier SET supplier_name=?, contact_name=?, phone=?, address=?,"
                + " remark=?, status=? WHERE id=?";
        return update(sql, supplier.getSupplierName(), supplier.getContactName(), supplier.getPhone(),
                supplier.getAddress(), supplier.getRemark(), supplier.getStatus(), supplier.getId());
    }

    public int deleteById(Integer id) throws SQLException {
        String sql = "DELETE FROM t_supplier WHERE id = ?";
        return update(sql, id);
    }

    /**
     * 统计该供应商关联的采购单数量（删除前校验）
     */
    public long countPurchaseBySupplier(Integer supplierId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_purchase_order WHERE supplier_id = ?";
        return queryCount(sql, supplierId);
    }
}
