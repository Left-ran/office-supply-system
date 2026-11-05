package com.office.dao;

import com.office.entity.Apply;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 领用/借用申请 DAO：t_apply
 */
public class ApplyDao extends BaseDao {

    private static final String BASE_SQL =
            "SELECT a.*, u1.real_name AS apply_user_name, d.dept_name AS dept_name,"
                    + " u2.real_name AS dept_audit_name, u3.real_name AS purch_audit_name,"
                    + " u4.real_name AS out_user_name"
                    + " FROM t_apply a"
                    + " LEFT JOIN t_user u1 ON a.apply_user_id = u1.id"
                    + " LEFT JOIN t_dept d ON a.dept_id = d.id"
                    + " LEFT JOIN t_user u2 ON a.dept_audit_id = u2.id"
                    + " LEFT JOIN t_user u3 ON a.purch_audit_id = u3.id"
                    + " LEFT JOIN t_user u4 ON a.out_user_id = u4.id";

    /**
     * 分页查询申请单
     *
     * @param keyword   申请单号/申请人姓名关键字
     * @param status    状态过滤，null 表示全部
     * @param applyUser 只查某申请人（普通员工查看自己 / 主管查看本部门）
     * @param deptId    部门过滤（部门主管审批时使用）
     */
    public List<Apply> findPage(String keyword, Integer status, Integer applyUser, Integer deptId,
                                int startIndex, int pageSize) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SQL).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        appendCondition(sql, params, keyword, status, applyUser, deptId);
        sql.append(" ORDER BY a.id DESC LIMIT ?,?");
        params.add(startIndex);
        params.add(pageSize);
        return queryBeanList(Apply.class, sql.toString(), params.toArray());
    }

    public long count(String keyword, Integer status, Integer applyUser, Integer deptId)
            throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM t_apply a"
                + " LEFT JOIN t_user u1 ON a.apply_user_id = u1.id WHERE 1=1");
        List<Object> params = new ArrayList<>();
        appendCondition(sql, params, keyword, status, applyUser, deptId);
        return queryCount(sql.toString(), params.toArray());
    }

    /**
     * 查询条件拼接（列表与统计共用，保证条件一致）
     */
    private void appendCondition(StringBuilder sql, List<Object> params, String keyword,
                                 Integer status, Integer applyUser, Integer deptId) {
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (a.apply_no LIKE ? OR u1.real_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (status != null) {
            sql.append(" AND a.status = ?");
            params.add(status);
        }
        if (applyUser != null && applyUser > 0) {
            sql.append(" AND a.apply_user_id = ?");
            params.add(applyUser);
        }
        if (deptId != null && deptId > 0) {
            sql.append(" AND a.dept_id = ?");
            params.add(deptId);
        }
    }

    public Apply findById(Integer id) throws SQLException {
        String sql = BASE_SQL + " WHERE a.id = ?";
        return queryBean(Apply.class, sql, id);
    }

    /**
     * 插入申请单主表，返回自增主键
     */
    public int insert(Apply apply) throws SQLException {
        String sql = "INSERT INTO t_apply(apply_no, apply_user_id, dept_id, apply_type, reason,"
                + " total_amount, status, remark) VALUES(?,?,?,?,?,?,?,?)";
        return insertReturnKey(sql, apply.getApplyNo(), apply.getApplyUserId(), apply.getDeptId(),
                apply.getApplyType(), apply.getReason(), apply.getTotalAmount(), apply.getStatus(),
                apply.getRemark());
    }

    /**
     * 【改动】简化审批：只更新状态、审批人、审批时间与意见
     * 仅当前状态为 0（待审批）时允许更新，防重复审批
     * 审批通过(1) 时由 Service 在事务中同时扣减库存；驳回(2) 只改状态
     */
    public int updateAudit(Integer id, Integer nextStatus, Integer auditUserId,
                           String remark) throws SQLException {
        String sql = "UPDATE t_apply SET status=?, dept_audit_id=?, dept_audit_time=NOW(),"
                + " dept_remark=? WHERE id=? AND status=0";
        return update(sql, nextStatus, auditUserId, remark, id);
    }

    public int deleteById(Integer id) throws SQLException {
        String sql = "DELETE FROM t_apply WHERE id = ?";
        return update(sql, id);
    }


    /**
     * 按状态统计（首页看板 / 待办数量）
     */
    public long countByStatus(Integer status) throws SQLException {
        if (status == null) {
            return queryCount("SELECT COUNT(*) FROM t_apply");
        }
        return queryCount("SELECT COUNT(*) FROM t_apply WHERE status = ?", status);
    }

    /**
     * 统计某状态 + 某部门的申请数量（部门主管待办）
     */
    public long countByStatusAndDept(Integer status, Integer deptId) throws SQLException {
        return queryCount("SELECT COUNT(*) FROM t_apply WHERE status = ? AND dept_id = ?", status, deptId);
    }
}
