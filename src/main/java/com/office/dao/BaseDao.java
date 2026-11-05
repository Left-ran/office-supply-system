package com.office.dao;

import com.office.util.DBUtil;
import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.GenerousBeanProcessor;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.RowProcessor;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO 基类
 * 1. 基于 Apache Commons DbUtils 的 QueryRunner 封装增删改查
 * 2. QueryRunner 不传 DataSource，统一从 DBUtil 取当前线程连接，
 * 从而支持 Service 层通过 DBUtil 开启/提交/回滚事务
 * 3. 统一使用 GenerousBeanProcessor，实现下划线字段名 -> 驼峰属性名自动映射
 * （如 create_time -> createTime、goods_name -> goodsName）
 * <p>
 * 子类只需要写 SQL 与参数
 */
public abstract class BaseDao {

    /**
     * 所有 DAO 共用一个 QueryRunner（无状态，线程安全）
     */
    protected final QueryRunner queryRunner = new QueryRunner();

    /**
     * 下划线转驼峰的行处理器
     */
    protected static final RowProcessor ROW_PROCESSOR = new BasicRowProcessor(new GenerousBeanProcessor());


    /**
     * 执行 update / insert / delete
     *
     * @param sql    SQL 语句
     * @param params 参数
     * @return 受影响行数
     */
    protected int update(String sql, Object... params) throws SQLException {
        return queryRunner.update(DBUtil.getConnection(), sql, params);
    }

    /**
     * 查询单个实体
     *
     * @param clazz  实体类型
     * @param sql    SQL 语句
     * @param params 参数
     */
    protected <T> T queryBean(Class<T> clazz, String sql, Object... params) throws SQLException {
        return queryRunner.query(DBUtil.getConnection(), sql, new BeanHandler<>(clazz, ROW_PROCESSOR), params);
    }

    /**
     * 查询实体列表
     *
     * @param clazz  实体类型
     * @param sql    SQL 语句
     * @param params 参数
     */
    protected <T> List<T> queryBeanList(Class<T> clazz, String sql, Object... params) throws SQLException {
        return queryRunner.query(DBUtil.getConnection(), sql, new BeanListHandler<>(clazz, ROW_PROCESSOR), params);
    }

    /**
     * 查询单个值（count / sum / 单列字符串等）
     *
     * @param sql    SQL 语句
     * @param params 参数
     */
    protected Object querySingle(String sql, Object... params) throws SQLException {
        return queryRunner.query(DBUtil.getConnection(), sql, new ScalarHandler<Object>(), params);
    }

    /**
     * 查询 long 值，用于 count(*)，NULL 时返回 0
     */
    protected long queryCount(String sql, Object... params) throws SQLException {
        Number number = queryRunner.query(DBUtil.getConnection(), sql, new ScalarHandler<Number>(), params);
        return number == null ? 0L : number.longValue();
    }

    /**
     * 自定义结果集处理器，用于复杂联表查询
     */
    protected <T> T query(String sql, ResultSetHandler<T> handler, Object... params) throws SQLException {
        return queryRunner.query(DBUtil.getConnection(), sql, handler, params);
    }

    /**
     * 插入并返回自增主键
     */
    protected int insertReturnKey(String sql, Object... params) throws SQLException {
        Number number = queryRunner.insert(DBUtil.getConnection(), sql, new ScalarHandler<Number>(), params);
        return number == null ? 0 : number.intValue();
    }

    /**
     * 批量插入（如批量写入明细），需在事务中使用
     */
    protected int[] batchInsert(String sql, Object[][] params) throws SQLException {
        return queryRunner.batch(DBUtil.getConnection(), sql, params);
    }
}
