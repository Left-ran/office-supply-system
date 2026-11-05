package com.office.service;

import com.office.dao.OperationLogDao;
import com.office.entity.OperationLog;
import com.office.util.PageUtil;
import com.office.util.RequestContext;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * 操作日志 Service
 * 关键操作（登录、增删改、审批、出入库等）统一调用 record 写入日志
 */
public class LogService {

    private final OperationLogDao logDao = new OperationLogDao();

    /**
     * 记录一条操作日志（写日志失败不影响主业务流程，仅打印堆栈）
     * ip 为空时自动取当前请求上下文中的客户端 IP
     */
    public void record(Integer userId, String userName, String module, String operation, String ip) {
        try {
            String clientIp = (ip == null || ip.isEmpty()) ? RequestContext.getIp() : ip;
            logDao.insert(new OperationLog(userId, userName, module, operation, clientIp));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 分页查询操作日志
     */
    public PageUtil<OperationLog> page(Integer pageNum, Integer pageSize, String keyword, String module) {
        PageUtil<OperationLog> page = new PageUtil<>(pageNum, pageSize);
        page.setKeyword(keyword);
        try {
            long total = logDao.count(keyword, module);
            page.setTotalCount((int) total);
            page.fixPageNum();
            page.setList(logDao.findPage(keyword, module, page.getStartIndex(), page.getPageSize()));
        } catch (SQLException e) {
            e.printStackTrace();
            page.setList(Collections.emptyList());
        }
        return page;
    }

    /**
     * 最近日志（首页看板）
     */
    public List<OperationLog> findLatest(int limit) {
        try {
            return logDao.findLatest(limit);
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /**
     * 所有日志模块名（筛选下拉）
     */
    public List<String> findAllModules() {
        try {
            return logDao.findAllModules();
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}
