package com.office.dao;

import com.office.entity.Dept;

import java.sql.SQLException;
import java.util.List;

/**
 * 部门 DAO：t_dept
 */
public class DeptDao extends BaseDao {

    /**
     * 所有启用部门（下拉框使用）
     */
    public List<Dept> findAll() throws SQLException {
        String sql = "SELECT d.*, u.real_name AS manager_name FROM t_dept d"
                + " LEFT JOIN t_user u ON d.manager_id = u.id"
                + " ORDER BY d.id";
        return queryBeanList(Dept.class, sql);
    }

    /**
     * 分页查询部门（关键字匹配部门名/编号），并关联查询主管姓名
     */
    public List<Dept> findPage(String keyword, int startIndex, int pageSize) throws SQLException {
        String sql = "SELECT d.*, u.real_name AS manager_name FROM t_dept d"
                + " LEFT JOIN t_user u ON d.manager_id = u.id"
                + " WHERE (d.dept_name LIKE ? OR d.dept_no LIKE ?)"
                + " ORDER BY d.id LIMIT ?,?";
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        return queryBeanList(Dept.class, sql, like, like, startIndex, pageSize);
    }

    public long count(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_dept WHERE dept_name LIKE ? OR dept_no LIKE ?";
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        return queryCount(sql, like, like);
    }

    public Dept findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM t_dept WHERE id = ?";
        return queryBean(Dept.class, sql, id);
    }

    public int insert(Dept dept) throws SQLException {
        String sql = "INSERT INTO t_dept(dept_no, dept_name, manager_id, phone, remark, status)"
                + " VALUES(?,?,?,?,?,?)";
        return update(sql, dept.getDeptNo(), dept.getDeptName(), dept.getManagerId(),
                dept.getPhone(), dept.getRemark(), dept.getStatus());
    }

    public int updateDept(Dept dept) throws SQLException {
        String sql = "UPDATE t_dept SET dept_no=?, dept_name=?, manager_id=?, phone=?, remark=?, status=?"
                + " WHERE id=?";
        return update(sql, dept.getDeptNo(), dept.getDeptName(), dept.getManagerId(),
                dept.getPhone(), dept.getRemark(), dept.getStatus(), dept.getId());
    }

    public int deleteById(Integer id) throws SQLException {
        String sql = "DELETE FROM t_dept WHERE id = ?";
        return update(sql, id);
    }

    /**
     * 统计部门下用户数量（删除前校验）
     */
    public long countUserByDept(Integer deptId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM t_user WHERE dept_id = ?";
        return queryCount(sql, deptId);
    }

    /**
     * 更新部门主管（用户被设置为主管时回写）
     */
    public int updateManager(Integer deptId, Integer managerId) throws SQLException {
        String sql = "UPDATE t_dept SET manager_id = ? WHERE id = ?";
        return update(sql, managerId, deptId);
    }
}
