package com.office.dao;

import com.office.entity.Role;

import java.sql.SQLException;
import java.util.List;

/**
 * 角色 DAO：t_role
 */
public class RoleDao extends BaseDao {

    /**
     * 查询所有启用角色（下拉框使用）
     */
    public List<Role> findAll() throws SQLException {
        String sql = "SELECT * FROM t_role ORDER BY id";
        return queryBeanList(Role.class, sql);
    }

    /**
     * 分页查询角色（关键字匹配角色名/编码）
     */
    public List<Role> findPage(String keyword, int startIndex, int pageSize) throws SQLException {
        String sql = "SELECT * FROM t_role WHERE 1=1"
                + " AND (role_name LIKE ? OR role_code LIKE ?)"
                + " ORDER BY id LIMIT ?,?";
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        return queryBeanList(Role.class, sql, like, like, startIndex, pageSize);
    }

    /**
     * 统计角色总数（分页用）
     */
    public long count(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_role WHERE 1=1 AND (role_name LIKE ? OR role_code LIKE ?)";
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        return queryCount(sql, like, like);
    }

    public Role findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM t_role WHERE id = ?";
        return queryBean(Role.class, sql, id);
    }

    public Role findByCode(String roleCode) throws SQLException {
        String sql = "SELECT * FROM t_role WHERE role_code = ?";
        return queryBean(Role.class, sql, roleCode);
    }

    public int insert(Role role) throws SQLException {
        String sql = "INSERT INTO t_role(role_code, role_name, description, status) VALUES(?,?,?,?)";
        return update(sql, role.getRoleCode(), role.getRoleName(), role.getDescription(), role.getStatus());
    }

    public int updateRole(Role role) throws SQLException {
        String sql = "UPDATE t_role SET role_code=?, role_name=?, description=?, status=? WHERE id=?";
        return update(sql, role.getRoleCode(), role.getRoleName(), role.getDescription(),
                role.getStatus(), role.getId());
    }

    public int deleteById(Integer id) throws SQLException {
        String sql = "DELETE FROM t_role WHERE id = ?";
        return update(sql, id);
    }

    /**
     * 统计某角色下用户数量（删除前校验）
     */
    public long countUserByRole(Integer roleId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_user WHERE role_id = ?";
        return queryCount(sql, roleId);
    }
}
