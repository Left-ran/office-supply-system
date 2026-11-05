package com.office.dao;

import com.office.entity.OperationLog;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志 DAO：t_operation_log
 */
public class OperationLogDao extends BaseDao {

    /**
     * 写入一条操作日志
     */
    public int insert(OperationLog log) throws SQLException {
        String sql = "INSERT INTO t_operation_log(user_id, user_name, module, operation, ip)"
                + " VALUES(?,?,?,?,?)";
        return update(sql, log.getUserId(), log.getUserName(), log.getModule(),
                log.getOperation(), log.getIp());
    }

    /**
     * 分页查询日志（关键字匹配操作人/操作内容，可按模块过滤）
     */
    public List<OperationLog> findPage(String keyword, String module, int startIndex, int pageSize)
            throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM t_operation_log WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (user_name LIKE ? OR operation LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (module != null && !module.isEmpty()) {
            sql.append(" AND module = ?");
            params.add(module);
        }
        sql.append(" ORDER BY id DESC LIMIT ?,?");
        params.add(startIndex);
        params.add(pageSize);
        return queryBeanList(OperationLog.class, sql.toString(), params.toArray());
    }

    public long count(String keyword, String module) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM t_operation_log WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (user_name LIKE ? OR operation LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (module != null && !module.isEmpty()) {
            sql.append(" AND module = ?");
            params.add(module);
        }
        return queryCount(sql.toString(), params.toArray());
    }

    /**
     * 最近 N 条日志（首页展示）
     */
    public List<OperationLog> findLatest(int limit) throws SQLException {
        String sql = "SELECT * FROM t_operation_log ORDER BY id DESC LIMIT ?";
        return queryBeanList(OperationLog.class, sql, limit);
    }

    /**
     * 查询所有出现过的模块名（日志页面筛选下拉）
     */
    public List<String> findAllModules() throws SQLException {
        String sql = "SELECT DISTINCT module FROM t_operation_log WHERE module IS NOT NULL";
        return queryBeanList(String.class, sql);
    }
}
