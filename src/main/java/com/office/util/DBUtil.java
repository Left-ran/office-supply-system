package com.office.util;

import com.alibaba.druid.pool.DruidDataSourceFactory;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库工具类
 * 1. 使用 Druid 连接池，配置读取 resources/druid.properties
 * 2. 使用 ThreadLocal 管理当前线程的连接，支持 Service 层事务
 */
public class DBUtil {

    /**
     * Druid 数据源（全局单例）
     */
    private static DataSource dataSource;

    /**
     * 当前线程持有的连接，用于事务控制
     */
    private static final ThreadLocal<Connection> THREAD_LOCAL = new ThreadLocal<>();

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("druid.properties")) {
            if (in == null) {
                throw new RuntimeException("未找到 druid.properties 配置文件");
            }
            Properties properties = new Properties();
            properties.load(in);
            // 通过工厂创建 Druid 数据源
            dataSource = DruidDataSourceFactory.createDataSource(properties);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("初始化 Druid 连接池失败：" + e.getMessage());
        } catch (Exception e) {
            throw new ExceptionInInitializerError("初始化 Druid 连接池失败：" + e.getMessage());
        }
    }

    /**
     * 获取数据源（供 DBUtils QueryRunner 使用）
     */
    public static DataSource getDataSource() {
        return dataSource;
    }

    /**
     * 获取连接：
     * 如果当前线程已存在连接（处于事务中），直接复用，保证事务内使用同一连接
     * 否则从事连接池取一个连接并绑定到当前线程
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = THREAD_LOCAL.get();
        if (conn == null) {
            conn = dataSource.getConnection();
            THREAD_LOCAL.set(conn);
        }
        return conn;
    }

    /**
     * 开启事务：关闭自动提交
     */
    public static void beginTransaction() throws SQLException {
        Connection conn = getConnection();
        conn.setAutoCommit(false);
    }

    /**
     * 提交事务并关闭连接
     */
    public static void commitTransaction() throws SQLException {
        Connection conn = THREAD_LOCAL.get();
        if (conn != null) {
            conn.commit();
        }
        close();
    }

    /**
     * 回滚事务并关闭连接
     */
    public static void rollbackTransaction() {
        Connection conn = THREAD_LOCAL.get();
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        close();
    }

    /**
     * 关闭连接（归还连接池）并清理 ThreadLocal
     */
    public static void close() {
        Connection conn = THREAD_LOCAL.get();
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            THREAD_LOCAL.remove();
        }
    }
}
