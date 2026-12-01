<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
    【修改】登录页 —— 商务简约风格，卡片居中布局
    1. 删除页面中所有演示账号文字信息
    2. 背景 #f5f7fa，登录卡片白色、圆角 12px、柔和阴影、内边距 40px
    3. 主标题 #163a70 深蓝加粗，副标题浅灰小号
    4. 输入框统一圆角 6px，hover / 聚焦变色；登录按钮全屏宽、深蓝底、白字、hover 加深
    5. 保留原有表单提交 action 与后端登录逻辑，仅调整前端 HTML + CSS
--%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>登录 - 办公用品管理系统</title>
    <style>
        /* ===== 基础重置 ===== */
        * {
            box-sizing: border-box;
        }

        html, body {
            margin: 0;
            padding: 0;
            height: 100%;
        }

        body {
            font-family: "Microsoft YaHei", "微软雅黑", "PingFang SC", "Helvetica Neue",
            Arial, sans-serif;
            background-color: #f5f7fa;
            color: #1f2937;
            -webkit-font-smoothing: antialiased;
            /* 卡片居中：flex 布局，垂直+水平居中 */
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 24px;
        }

        /* ===== 登录卡片 ===== */
        .login-card {
            width: 100%;
            max-width: 420px;
            background: #ffffff;
            border-radius: 12px;
            /* 柔和阴影 */
            box-shadow: 0 4px 24px rgba(22, 58, 112, .08), 0 1px 4px rgba(22, 58, 112, .04);
            padding: 40px;
        }

        /* ===== 标题区 ===== */
        .login-card h1 {
            margin: 0 0 10px;
            font-size: 26px;
            font-weight: 700;
            letter-spacing: 1px;
            text-align: center;
            color: #163a70;                 /* 深蓝主标题 */
        }

        .login-card .subtitle {
            margin: 0 0 32px;
            font-size: 13px;                /* 浅灰小号副标题 */
            color: #8c93a1;
            text-align: center;
            letter-spacing: .5px;
        }

        /* ===== 提示信息 ===== */
        .msg {
            margin-bottom: 20px;
            padding: 11px 14px;
            border-radius: 6px;
            font-size: 13px;
            line-height: 1.6;
        }

        .msg-error {
            background: #fff2f0;
            border: 1px solid #ffccc7;
            color: #cf1322;
        }

        .msg-success {
            background: #f0f7ff;
            border: 1px solid #cfe3fc;
            color: #163a70;
        }

        /* ===== 表单 ===== */
        .form-group {
            margin-bottom: 20px;
        }

        /* 表单 label 文字 */
        .form-group label {
            display: block;
            margin-bottom: 8px;
            font-size: 14px;
            font-weight: 600;
            color: #374151;
        }

        /* 输入框统一样式：圆角 6px */
        .form-group input {
            width: 100%;
            height: 44px;
            padding: 0 14px;
            border: 1px solid #dfe3e8;
            border-radius: 6px;
            background: #ffffff;
            font-size: 15px;
            font-family: inherit;
            color: #1f2937;
            outline: none;
            transition: border-color .18s ease, box-shadow .18s ease, background-color .18s ease;
        }

        /* 输入框 hover 变色 */
        .form-group input:hover {
            border-color: #b9c2cf;
        }

        /* 输入框聚焦变色 */
        .form-group input:focus {
            border-color: #163a70;
            background: #fdfefe;
            box-shadow: 0 0 0 3px rgba(22, 58, 112, .10);
        }

        /* 占位符颜色 */
        .form-group input::placeholder {
            color: #a8b0bd;
        }

        /* ===== 登录按钮 ===== */
        .btn-login {
            width: 100%;                    /* 全屏宽 */
            height: 46px;
            margin-top: 8px;
            border: none;
            border-radius: 6px;
            background: #163a70;            /* 深蓝底 */
            color: #ffffff;                 /* 白字 */
            font-size: 16px;
            font-weight: 600;
            font-family: inherit;
            letter-spacing: 4px;
            cursor: pointer;
            transition: background-color .18s ease, box-shadow .18s ease;
        }

        /* 按钮 hover 加深 */
        .btn-login:hover {
            background: #0f2b56;
            box-shadow: 0 4px 12px rgba(22, 58, 112, .22);
        }

        .btn-login:active {
            background: #0a1f40;
        }

        /* ===== 底部说明（无演示账号信息） ===== */
        .login-footer {
            margin-top: 28px;
            padding-top: 18px;
            border-top: 1px solid #eef1f5;
            font-size: 12px;
            color: #a8b0bd;
            text-align: center;
            line-height: 1.7;
        }

        /* ===== 小屏适配 ===== */
        @media (max-width: 480px) {
            .login-card {
                padding: 32px 24px;
            }

            .login-card h1 {
                font-size: 22px;
            }
        }
    </style>
</head>
<body>

<div class="login-card">
    <%-- 主标题 / 副标题 --%>
    <h1>办公用品管理系统</h1>
    <p class="subtitle">企业办公用品采购与领用管理平台</p>

    <%-- 登录失败提示（账号不存在 / 密码错误 / 系统异常） --%>
    <c:if test="${not empty errorMsg}">
        <div class="msg msg-error">${errorMsg}</div>
    </c:if>

    <%-- 会话超时提示 --%>
    <c:if test="${param.msg eq 'timeout'}">
        <div class="msg msg-error">登录状态已失效，请重新登录</div>
    </c:if>

    <%-- 退出成功提示 --%>
    <c:if test="${param.msg eq 'logout'}">
        <div class="msg msg-success">您已安全退出系统</div>
    </c:if>

    <%-- 保留原有表单提交 action，后端登录逻辑不变 --%>
    <form action="${pageContext.request.contextPath}/login?action=doLogin" method="post">
        <div class="form-group">
            <label for="username">登录账号</label>
            <input type="text" id="username" name="username" placeholder="请输入登录账号"
                   value="${username}" autocomplete="off" required>
        </div>

        <div class="form-group">
            <label for="password">登录密码</label>
            <input type="password" id="password" name="password" placeholder="请输入登录密码"
                   autocomplete="off" required>
        </div>

        <button type="submit" class="btn-login">登 录</button>
    </form>

    <div class="login-footer">
        请使用管理员分配的账号登录系统
    </div>
</div>

</body>
</html>
