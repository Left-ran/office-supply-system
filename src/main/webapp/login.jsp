<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 【修改】登录页：居中登录卡片 + 蓝色标题 + 全屏宽蓝色登录按钮，统一商务蓝主题 --%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>登录 - 企业办公用品采购与领用管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="login-body">
<div class="login-box">
    <h1>办公用品管理系统</h1>
    <div class="sub-title">企业办公用品采购与领用管理平台</div>

    <%-- 登录失败提示（账号不存在 / 密码错误） --%>
    <c:if test="${not empty errorMsg}">
        <div class="error">${errorMsg}</div>
    </c:if>

    <%-- 会话超时 / 退出提示 --%>
    <c:if test="${param.msg eq 'timeout'}">
        <div class="error">登录状态已失效，请重新登录</div>
    </c:if>
    <c:if test="${param.msg eq 'logout'}">
        <div class="alert alert-success">您已安全退出系统</div>
    </c:if>

    <%-- 表单垂直排布：账号 → 密码 → 全屏宽登录按钮 --%>
    <form action="${pageContext.request.contextPath}/login?action=doLogin" method="post">
        <div class="form-row">
            <input type="text" name="username" placeholder="请输入登录账号"
                   value="${username}" autocomplete="off" required>
        </div>
        <div class="form-row">
            <input type="password" name="password" placeholder="请输入登录密码" required>
        </div>
        <button type="submit">登 录</button>
    </form>

    <div class="tips">
        演示账号（密码均为 123456，全部账号已放开登录权限）：<br>
        系统管理员 admin ｜ 采购管理员 purch ｜ 仓库管理员 stock<br>
        部门主管 dept1、dept2 ｜ 普通员工 emp1、emp2
    </div>
</div>
</body>
</html>
