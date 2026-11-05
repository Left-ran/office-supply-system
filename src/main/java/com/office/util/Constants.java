package com.office.util;

/**
 * 系统常量：角色编码、各类状态码、session key
 * <p>
 * 【精简改造】系统仅保留四个核心模块：采购管理、库存管理、领用管理、审批管理。
 * 状态常量同步简化为最简模型，数据库字段注释保持不变以兼容已有数据。
 */
public class Constants {

    // ---------------- Session / 请求相关 ----------------
    /**
     * session 中保存登录用户的 key
     */
    public static final String SESSION_USER = "loginUser";

    // ---------------- 角色编码 ----------------
    public static final String ROLE_EMP = "EMP";       // 普通员工：提交领用申请
    public static final String ROLE_DEPT = "DEPT";     // 部门主管：审批领用申请
    public static final String ROLE_PURCH = "PURCH";   // 采购管理员：采购管理
    public static final String ROLE_STOCK = "STOCK";   // 仓库管理员：库存管理
    public static final String ROLE_ADMIN = "ADMIN";   // 系统管理员：全部模块

    // ---------------- 通用状态 ----------------
    public static final int STATUS_ENABLE = 1;
    public static final int STATUS_DISABLE = 0;

    // ---------------- 申请类型（精简后仅保留领用） ----------------
    public static final int APPLY_TYPE_USE = 1;      // 领用（不归还）

    // ---------------- 领用申请状态 t_apply.status（精简模型） ----------------
    /**
     * 待审批：员工提交后进入该状态，等待管理人员处理
     */
    public static final int APPLY_PENDING = 0;
    /**
     * 已通过：审批同意，系统已在事务中扣减库存
     */
    public static final int APPLY_APPROVED = 1;
    /**
     * 已驳回：审批不通过，库存不变
     */
    public static final int APPLY_REJECTED = 2;

    // ---------------- 采购单状态 t_purchase_order.status（精简模型） ----------------
    /**
     * 待入库：采购单新建后即等待仓库入库
     */
    public static final int PURCHASE_PENDING_IN = 0;
    /**
     * 已入库：仓库执行入库后库存已增加
     */
    public static final int PURCHASE_IN = 3;

    // ---------------- 审批动作 ----------------
    public static final int AUDIT_PASS = 1;             // 同意
    public static final int AUDIT_REJECT = 2;           // 驳回

    // ---------------- 操作日志模块名 ----------------
    public static final String LOG_MODULE_SYSTEM = "系统";
    public static final String LOG_MODULE_STOCK = "库存管理";
    public static final String LOG_MODULE_PURCHASE = "采购管理";
    public static final String LOG_MODULE_APPLY = "领用申请";
    public static final String LOG_MODULE_AUDIT = "审批管理";

    private Constants() {
    }
}

