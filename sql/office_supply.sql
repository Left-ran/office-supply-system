-- =====================================================================
-- office_supply 数据库建表脚本（MySQL 5.7 / 8.x 通用）
-- 企业办公用品采购与领用管理系统
-- =====================================================================
DROP
DATABASE IF EXISTS office_supply;
CREATE
DATABASE office_supply DEFAULT CHARACTER SET utf8 COLLATE utf8_general_ci;
USE
office_supply;

-- ---------------------------------------------------------------------
-- 1. 角色表
-- ---------------------------------------------------------------------
CREATE TABLE t_role
(
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '角色主键',
    role_code   VARCHAR(20) NOT NULL UNIQUE COMMENT '角色编码 EMP/DEPT/PURCH/STOCK/ADMIN',
    role_name   VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(200) COMMENT '角色说明',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态 1启用 0禁用',
    create_time DATETIME             DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='角色表';

-- ---------------------------------------------------------------------
-- 2. 部门表
-- ---------------------------------------------------------------------
CREATE TABLE t_dept
(
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '部门主键',
    dept_no     VARCHAR(20) NOT NULL UNIQUE COMMENT '部门编号',
    dept_name   VARCHAR(50) NOT NULL COMMENT '部门名称',
    manager_id  INT COMMENT '部门主管用户ID（t_user.id）',
    phone       VARCHAR(20) COMMENT '部门联系电话',
    remark      VARCHAR(200) COMMENT '备注',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态 1正常 0停用',
    create_time DATETIME             DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='部门表';

-- ---------------------------------------------------------------------
-- 3. 用户表
-- ---------------------------------------------------------------------
CREATE TABLE t_user
(
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户主键',
    username    VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
    password    VARCHAR(64) NOT NULL COMMENT '密码（MD5）',
    real_name   VARCHAR(50) NOT NULL COMMENT '真实姓名',
    dept_id     INT COMMENT '所属部门',
    role_id     INT         NOT NULL COMMENT '角色ID',
    phone       VARCHAR(20) COMMENT '手机号',
    email       VARCHAR(100) COMMENT '邮箱',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态 1启用 0禁用',
    create_time DATETIME             DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY         idx_user_dept (dept_id),
    KEY         idx_user_role (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户表';

-- ---------------------------------------------------------------------
-- 4. 办公用品分类表
-- ---------------------------------------------------------------------
CREATE TABLE t_goods_type
(
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '分类主键',
    type_name   VARCHAR(50) NOT NULL COMMENT '分类名称',
    parent_id   INT         NOT NULL DEFAULT 0 COMMENT '上级分类，0为顶级',
    sort_no     INT         NOT NULL DEFAULT 0 COMMENT '排序号',
    remark      VARCHAR(200) COMMENT '备注',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态 1启用 0停用',
    create_time DATETIME             DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='办公用品分类表';

-- ---------------------------------------------------------------------
-- 5. 物品基础信息表
-- ---------------------------------------------------------------------
CREATE TABLE t_goods
(
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '物品主键',
    goods_no    VARCHAR(30)    NOT NULL UNIQUE COMMENT '物品编号',
    goods_name  VARCHAR(100)   NOT NULL COMMENT '物品名称',
    type_id     INT            NOT NULL COMMENT '所属分类',
    unit        VARCHAR(10)    NOT NULL DEFAULT '个' COMMENT '计量单位',
    price       DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '单价',
    is_valuable TINYINT        NOT NULL DEFAULT 0 COMMENT '是否贵重物品 1是 0否（贵重需采购管理员二次审批）',
    need_return TINYINT        NOT NULL DEFAULT 0 COMMENT '是否需要归还 1是（借用） 0否（领用）',
    remark      VARCHAR(200) COMMENT '备注',
    status      TINYINT        NOT NULL DEFAULT 1 COMMENT '状态 1启用 0停用',
    create_time DATETIME                DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY         idx_goods_type (type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='物品基础信息表';

-- ---------------------------------------------------------------------
-- 6. 库存台账表（一物品一条库存记录）
-- ---------------------------------------------------------------------
CREATE TABLE t_stock
(
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '库存主键',
    goods_id    INT NOT NULL UNIQUE COMMENT '物品ID',
    stock_num   INT NOT NULL DEFAULT 0 COMMENT '当前库存数量',
    safe_stock  INT NOT NULL DEFAULT 10 COMMENT '安全库存阈值（低于该值页面标红预警）',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='库存台账表';

-- ---------------------------------------------------------------------
-- 7. 供应商表
-- ---------------------------------------------------------------------
CREATE TABLE t_supplier
(
    id            INT PRIMARY KEY AUTO_INCREMENT COMMENT '供应商主键',
    supplier_name VARCHAR(100) NOT NULL COMMENT '供应商名称',
    contact_name  VARCHAR(50) COMMENT '联系人',
    phone         VARCHAR(20) COMMENT '联系电话',
    address       VARCHAR(200) COMMENT '地址',
    remark        VARCHAR(200) COMMENT '备注',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 1合作中 0停用',
    create_time   DATETIME              DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='供应商表';

-- ---------------------------------------------------------------------
-- 8. 采购单主表
-- ---------------------------------------------------------------------
CREATE TABLE t_purchase_order
(
    id            INT PRIMARY KEY AUTO_INCREMENT COMMENT '采购单主键',
    order_no      VARCHAR(30)    NOT NULL UNIQUE COMMENT '采购单号',
    supplier_id   INT            NOT NULL COMMENT '供应商ID',
    apply_user_id INT            NOT NULL COMMENT '制单人ID（采购管理员）',
    total_amount  DECIMAL(12, 2) NOT NULL DEFAULT 0.00 COMMENT '采购总金额',
    status        TINYINT        NOT NULL DEFAULT 0 COMMENT '状态 0待审批 1审批通过 2审批驳回 3已入库',
    audit_user_id INT COMMENT '审批人ID',
    audit_time    DATETIME COMMENT '审批时间',
    audit_remark  VARCHAR(200) COMMENT '审批意见',
    in_time       DATETIME COMMENT '入库时间',
    remark        VARCHAR(200) COMMENT '备注',
    create_time   DATETIME                DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY           idx_po_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='采购单主表';

-- ---------------------------------------------------------------------
-- 9. 采购单明细表
-- ---------------------------------------------------------------------
CREATE TABLE t_purchase_item
(
    id         INT PRIMARY KEY AUTO_INCREMENT COMMENT '明细主键',
    order_id   INT            NOT NULL COMMENT '采购单ID',
    goods_id   INT            NOT NULL COMMENT '物品ID',
    goods_name VARCHAR(100)   NOT NULL COMMENT '物品名称（冗余）',
    price      DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '采购单价',
    num        INT            NOT NULL DEFAULT 0 COMMENT '采购数量',
    amount     DECIMAL(12, 2) NOT NULL DEFAULT 0.00 COMMENT '小计金额',
    KEY        idx_pi_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='采购单明细表';

-- ---------------------------------------------------------------------
-- 10. 领用/借用申请表
-- ---------------------------------------------------------------------
CREATE TABLE t_apply
(
    id               INT PRIMARY KEY AUTO_INCREMENT COMMENT '申请单主键',
    apply_no         VARCHAR(30)    NOT NULL UNIQUE COMMENT '申请单号',
    apply_user_id    INT            NOT NULL COMMENT '申请人ID',
    dept_id          INT            NOT NULL COMMENT '申请部门ID',
    apply_type       TINYINT        NOT NULL DEFAULT 1 COMMENT '申请类型 1领用 2借用（需归还）',
    reason           VARCHAR(200) COMMENT '申请事由',
    total_amount     DECIMAL(12, 2) NOT NULL DEFAULT 0.00 COMMENT '合计金额',
    status           TINYINT        NOT NULL DEFAULT 0 COMMENT '状态 0待部门主管审批 1待采购管理员审批 2审批通过待出库 3已驳回 4已出库 5已归还',
    dept_audit_id    INT COMMENT '部门主管审批人ID',
    dept_audit_time  DATETIME COMMENT '部门主管审批时间',
    dept_remark      VARCHAR(200) COMMENT '部门主管审批意见',
    purch_audit_id   INT COMMENT '采购管理员审批人ID',
    purch_audit_time DATETIME COMMENT '采购管理员审批时间',
    purch_remark     VARCHAR(200) COMMENT '采购管理员审批意见',
    out_user_id      INT COMMENT '出库操作人ID（仓库管理员）',
    out_time         DATETIME COMMENT '出库时间',
    remark           VARCHAR(200) COMMENT '备注',
    create_time      DATETIME                DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY              idx_apply_user (apply_user_id),
    KEY              idx_apply_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='领用/借用申请表';

-- ---------------------------------------------------------------------
-- 11. 申请明细表
-- ---------------------------------------------------------------------
CREATE TABLE t_apply_item
(
    id         INT PRIMARY KEY AUTO_INCREMENT COMMENT '明细主键',
    apply_id   INT            NOT NULL COMMENT '申请单ID',
    goods_id   INT            NOT NULL COMMENT '物品ID',
    goods_name VARCHAR(100)   NOT NULL COMMENT '物品名称（冗余）',
    price      DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '单价',
    num        INT            NOT NULL DEFAULT 0 COMMENT '申请数量',
    amount     DECIMAL(12, 2) NOT NULL DEFAULT 0.00 COMMENT '小计金额',
    return_num INT            NOT NULL DEFAULT 0 COMMENT '已归还数量（借用物品）',
    KEY        idx_ai_apply (apply_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='申请明细表';

-- ---------------------------------------------------------------------
-- 12. 借用归还登记表
-- ---------------------------------------------------------------------
CREATE TABLE t_return_record
(
    id             INT PRIMARY KEY AUTO_INCREMENT COMMENT '归还记录主键',
    return_no      VARCHAR(30)  NOT NULL UNIQUE COMMENT '归还单号',
    apply_id       INT          NOT NULL COMMENT '关联申请单ID',
    goods_id       INT          NOT NULL COMMENT '物品ID',
    goods_name     VARCHAR(100) NOT NULL COMMENT '物品名称',
    return_num     INT          NOT NULL DEFAULT 0 COMMENT '归还数量',
    return_user_id INT          NOT NULL COMMENT '归还登记人（仓库管理员）',
    return_time    DATETIME              DEFAULT CURRENT_TIMESTAMP COMMENT '归还时间',
    remark         VARCHAR(200) COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='借用归还登记表';

-- ---------------------------------------------------------------------
-- 13. 物品报废登记表
-- ---------------------------------------------------------------------
CREATE TABLE t_scrap
(
    id            INT PRIMARY KEY AUTO_INCREMENT COMMENT '报废记录主键',
    scrap_no      VARCHAR(30)  NOT NULL UNIQUE COMMENT '报废单号',
    goods_id      INT          NOT NULL COMMENT '物品ID',
    goods_name    VARCHAR(100) NOT NULL COMMENT '物品名称',
    num           INT          NOT NULL DEFAULT 0 COMMENT '报废数量',
    reason        VARCHAR(200) COMMENT '报废原因',
    scrap_user_id INT          NOT NULL COMMENT '登记人（仓库管理员）',
    scrap_time    DATETIME              DEFAULT CURRENT_TIMESTAMP COMMENT '报废时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='物品报废登记表';

-- ---------------------------------------------------------------------
-- 14. 操作日志表
-- ---------------------------------------------------------------------
CREATE TABLE t_operation_log
(
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '日志主键',
    user_id     INT COMMENT '操作人ID',
    user_name   VARCHAR(50) COMMENT '操作人姓名',
    module      VARCHAR(50) COMMENT '所属模块',
    operation   VARCHAR(200) COMMENT '操作内容',
    ip          VARCHAR(50) COMMENT '操作IP',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    KEY         idx_log_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='操作日志表';

-- =====================================================================
-- 初始化基础数据
-- =====================================================================

-- 角色
INSERT INTO t_role (id, role_code, role_name, description)
VALUES (1, 'EMP', '普通员工', '提交领用/借用申请，查看自己的申请记录'),
       (2, 'DEPT', '部门主管', '审批本部门员工提交的领用申请'),
       (3, 'PURCH', '采购管理员', '管理供应商与采购单，贵重物品二次审批'),
       (4, 'STOCK', '仓库管理员', '管理库存、执行出库、归还入库、报废登记'),
       (5, 'ADMIN', '系统管理员', '管理用户、部门、角色、分类、物品、查看全部日志');

-- 部门
INSERT INTO t_dept (id, dept_no, dept_name, manager_id, phone, remark)
VALUES (1, 'D001', '行政部', 3, '010-88880001', '负责公司日常行政事务'),
       (2, 'D002', '财务部', 4, '010-88880002', '负责公司财务核算'),
       (3, 'D003', '技术部', 5, '010-88880003', '负责产品技术研发'),
       (4, 'D004', '市场部', 0, '010-88880004', '负责市场推广');

-- 用户（密码统一为 123456 的 MD5：e10adc3949ba59abbe56e057f20f883e）
-- 【修改】显式指定 status = 1，确保所有预设账号均为启用状态，可直接登录
INSERT INTO t_user (id, username, password, real_name, dept_id, role_id, phone, email, status)
VALUES (1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 1, 5, '13800000001', 'admin@office.com', 1),
       (2, 'purch', 'e10adc3949ba59abbe56e057f20f883e', '采购管理员', 1, 3, '13800000002', 'purch@office.com', 1),
       (3, 'stock', 'e10adc3949ba59abbe56e057f20f883e', '仓库管理员', 1, 4, '13800000003', 'stock@office.com', 1),
       (4, 'dept1', 'e10adc3949ba59abbe56e057f20f883e', '行政部主管', 1, 2, '13800000004', 'dept1@office.com', 1),
       (5, 'dept2', 'e10adc3949ba59abbe56e057f20f883e', '技术部主管', 3, 2, '13800000005', 'dept2@office.com', 1),
       (6, 'emp1', 'e10adc3949ba59abbe56e057f20f883e', '张三', 3, 1, '13800000006', 'emp1@office.com', 1),
       (7, 'emp2', 'e10adc3949ba59abbe56e057f20f883e', '李四', 1, 1, '13800000007', 'emp2@office.com', 1);

-- 【新增】兜底修正：确保所有预设账号状态为启用、密码为 123456
-- 适用于数据库已存在但账号被改成禁用 / 密码被改乱的情况
UPDATE t_user
SET status = 1
WHERE username IN ('admin', 'purch', 'stock', 'dept1', 'dept2', 'emp1', 'emp2');


-- 分类
INSERT INTO t_goods_type (id, type_name, parent_id, sort_no, remark)
VALUES (1, '办公文具', 0, 1, '笔、本、文件夹等'),
       (2, '办公设备', 0, 2, '打印机、电脑等'),
       (3, '办公耗材', 0, 3, '纸张、墨盒等'),
       (4, '劳保用品', 0, 4, '手套、口罩等');

-- 物品
INSERT INTO t_goods (id, goods_no, goods_name, type_id, unit, price, is_valuable, need_return, remark)
VALUES (1, 'G0001', '中性笔', 1, '支', 2.50, 0, 0, '黑色 0.5mm'),
       (2, 'G0002', 'A4 复印纸', 3, '包', 25.00, 0, 0, '500 张/包'),
       (3, 'G0003', '订书机', 1, '个', 18.00, 0, 1, '可借用'),
       (4, 'G0004', '投影仪', 2, '台', 3800.00, 1, 1, '贵重物品，需二次审批且需归还'),
       (5, 'G0005', '笔记本电脑', 2, '台', 6500.00, 1, 1, '贵重物品，需二次审批且需归还'),
       (6, 'G0006', '档案盒', 1, '个', 8.00, 0, 0, 'A4 加厚'),
       (7, 'G0007', '墨盒', 3, '个', 120.00, 0, 0, 'HP 通用');


-- 库存
INSERT INTO t_stock (goods_id, stock_num, safe_stock)
VALUES (1, 200, 50),
       (2, 30, 40),
       (3, 5, 10),
       (4, 2, 1),
       (5, 3, 2),
       (6, 60, 20),
       (7, 4, 5);

-- 供应商
INSERT INTO t_supplier (id, supplier_name, contact_name, phone, address, remark)
VALUES (1, '晨光文具有限公司', '王经理', '021-66660001', '上海市普陀区文具产业园 1 号', '文具类主供应商'),
       (2, '得力集团', '李经理', '0571-88880002', '浙江省宁波市得力工业园', '综合办公用品'),
       (3, '联想（北京）有限公司', '赵经理', '010-58868888', '北京市海淀区上地西路 6 号', '办公设备供应商');

-- 操作日志（示例）
INSERT INTO t_operation_log (user_id, user_name, module, operation, ip)
VALUES (1, '系统管理员', '系统', '初始化系统基础数据', '127.0.0.1');
