package com.office.dao;

import com.office.entity.User;

import java.sql.SQLException;
import java.util.List;

/**
 * 用户 DAO：t_user
 * 登录与列表查询都联表取出部门名称、角色编码/角色名称
 */
public class UserDao extends BaseDao {

    /**
     * 联表查询公共字段
     */
    private static final String BASE_SQL =
            "SELECT u.*, d.dept_name AS dept_name, r.role_name AS role_name, r.role_code AS role_code"
                    + " FROM t_user u"
                    + " LEFT JOIN t_dept d ON u.dept_id = d.id"
                    + " LEFT JOIN t_role r ON u.role_id = r.id";

    /**
     * 根据账号查询用户（登录使用），含部门与角色信息
     */
    public User findByUsername(String username) throws SQLException {
        String sql = BASE_SQL + " WHERE u.username = ?";
        return queryBean(User.class, sql, username);
    }

    public User findById(Integer id) throws SQLException {
        String sql = BASE_SQL + " WHERE u.id = ?";
        return queryBean(User.class, sql, id);
    }

    /**
     * 分页查询用户（关键字匹配账号/姓名，可按部门、角色过滤）
     */
    public List<User> findPage(String keyword, Integer deptId, Integer roleId,
                               int startIndex, int pageSize) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SQL).append(" WHERE 1=1");
        List<Object> params = new java.util.ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (u.username LIKE ? OR u.real_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (deptId != null && deptId > 0) {
            sql.append(" AND u.dept_id = ?");
            params.add(deptId);
        }
        if (roleId != null && roleId > 0) {
            sql.append(" AND u.role_id = ?");
            params.add(roleId);
        }
        sql.append(" ORDER BY u.id LIMIT ?,?");
        params.add(startIndex);
        params.add(pageSize);
        return queryBeanList(User.class, sql.toString(), params.toArray());
    }

    /**
     * 统计用户总数（分页用）
     */
    public long count(String keyword, Integer deptId, Integer roleId) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM t_user u WHERE 1=1");
        List<Object> params = new java.util.ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (u.username LIKE ? OR u.real_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (deptId != null && deptId > 0) {
            sql.append(" AND u.dept_id = ?");
            params.add(deptId);
        }
        if (roleId != null && roleId > 0) {
            sql.append(" AND u.role_id = ?");
            params.add(roleId);
        }
        return queryCount(sql.toString(), params.toArray());
    }

    /**
     * 按角色编码查询用户（如查询所有部门主管）
     */
    public List<User> findByRoleCode(String roleCode) throws SQLException {
        String sql = BASE_SQL + " WHERE r.role_code = ? AND u.status = 1";
        return queryBeanList(User.class, sql, roleCode);
    }

    /**
     * 按部门查询该部门的部门主管
     */
    public User findDeptManager(Integer deptId) throws SQLException {
        String sql = BASE_SQL + " WHERE u.dept_id = ? AND r.role_code = 'DEPT' AND u.status = 1 LIMIT 1";
        return queryBean(User.class, sql, deptId);
    }

    public int insert(User user) throws SQLException {
        String sql = "INSERT INTO t_user(username, password, real_name, dept_id, role_id, phone, email, status)"
                + " VALUES(?,?,?,?,?,?,?,?)";
        return update(sql, user.getUsername(), user.getPassword(), user.getRealName(), user.getDeptId(),
                user.getRoleId(), user.getPhone(), user.getEmail(), user.getStatus());
    }

    public int updateUser(User user) throws SQLException {
        String sql = "UPDATE t_user SET real_name=?, dept_id=?, role_id=?, phone=?, email=?, status=?"
                + " WHERE id=?";
        return update(sql, user.getRealName(), user.getDeptId(), user.getRoleId(),
                user.getPhone(), user.getEmail(), user.getStatus(), user.getId());
    }

    /**
     * 修改密码（MD5 密文）
     */
    public int updatePassword(Integer id, String password) throws SQLException {
        String sql = "UPDATE t_user SET password = ? WHERE id = ?";
        return update(sql, password, id);
    }

    /**
     * 【新增】修改用户状态
     * 用途：登录时自愈历史数据（status 为空/非启用的账号自动修正为启用）
     */
    public int updateStatus(Integer id, Integer status) throws SQLException {
        String sql = "UPDATE t_user SET status = ? WHERE id = ?";
        return update(sql, status, id);
    }


    public int deleteById(Integer id) throws SQLException {
        String sql = "DELETE FROM t_user WHERE id = ?";
        return update(sql, id);
    }

    /**
     * 统计同名账号数量（账号唯一性校验）,excludeId 为空时表示新增
     */
    public long countUsername(String username, Integer excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_user WHERE username = ?";
        if (excludeId != null && excludeId > 0) {
            sql += " AND id <> ?";
            return queryCount(sql, username, excludeId);
        }
        return queryCount(sql, username);
    }
}
