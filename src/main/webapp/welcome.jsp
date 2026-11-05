<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 首页看板（【精简改造】）：只展示四个核心模块的关键数字 --%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>首页看板</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%-- 欢迎卡片：主标题 28px --%>
<div class="panel">
    <h1>您好，${sessionScope.loginUser.realName}</h1>
    <p style="color:#6b7280;line-height:1.9;margin:0;font-size:15px">
        当前账号：<b style="color:#1f2937">${sessionScope.loginUser.username}</b>
        　角色：<b style="color:#1f2937">${sessionScope.loginUser.roleName}</b>
        　所属部门：<b style="color:#1f2937">${sessionScope.loginUser.deptName}</b><br>
        系统仅包含采购管理、库存管理、领用管理、审批管理四个模块，请从左侧菜单选择办理。
    </p>
</div>

<%-- 统计卡片：四个核心数字 --%>
<div class="card-list">
    <div class="card ${pendingCount > 0 ? 'warning' : ''}">
        <div class="card-label">待审批领用申请</div>
        <div class="card-value">${pendingCount}</div>
    </div>
    <div class="card">
        <div class="card-label">待入库采购单</div>
        <div class="card-value">${pendingInbound}</div>
    </div>
    <div class="card">
        <div class="card-label">库存物品种类</div>
        <div class="card-value">${stockKinds}</div>
    </div>
    <div class="card ${warningCount > 0 ? 'danger' : 'success'}">
        <div class="card-label">库存预警数量</div>
        <div class="card-value">${warningCount}</div>
    </div>
</div>

<%-- 快捷入口：按角色展示 --%>
<div class="panel">
    <h3 class="panel-title">快捷操作</h3>
    <div style="display:flex;flex-wrap:wrap;gap:12px">
        <a class="btn" href="${pageContext.request.contextPath}/apply/toAdd">提交领用申请</a>
        <a class="btn btn-default" href="${pageContext.request.contextPath}/apply/list">领用申请记录</a>

        <c:if test="${sessionScope.loginUser.roleCode eq 'ADMIN' or sessionScope.loginUser.roleCode eq 'PURCH'}">
            <a class="btn btn-default" href="${pageContext.request.contextPath}/purchase/toAdd">新增采购单</a>
        </c:if>
        <c:if test="${sessionScope.loginUser.roleCode eq 'ADMIN' or sessionScope.loginUser.roleCode eq 'PURCH'
                    or sessionScope.loginUser.roleCode eq 'STOCK'}">
            <a class="btn btn-default" href="${pageContext.request.contextPath}/purchase/list">采购记录</a>
        </c:if>
        <c:if test="${sessionScope.loginUser.roleCode eq 'ADMIN' or sessionScope.loginUser.roleCode eq 'STOCK'}">
            <a class="btn btn-default" href="${pageContext.request.contextPath}/stock/toInbound">物品入库</a>
        </c:if>
        <c:if test="${sessionScope.loginUser.roleCode eq 'ADMIN' or sessionScope.loginUser.roleCode eq 'STOCK'
                    or sessionScope.loginUser.roleCode eq 'PURCH'}">
            <a class="btn btn-default" href="${pageContext.request.contextPath}/stock/list">库存信息查询</a>
        </c:if>
        <c:if test="${sessionScope.loginUser.roleCode eq 'ADMIN' or sessionScope.loginUser.roleCode eq 'DEPT'
                    or sessionScope.loginUser.roleCode eq 'PURCH'}">
            <a class="btn btn-default" href="${pageContext.request.contextPath}/audit/list">领用申请审批</a>
        </c:if>
    </div>
</div>

<%-- 模块说明 --%>
<div class="panel">
    <h3 class="panel-title">系统功能说明</h3>
    <table class="data-table">
        <thead>
        <tr>
            <th style="width:150px">模块</th>
            <th>功能</th>
        </tr>
        </thead>
        <tbody>
        <tr>
            <td>采购管理</td>
            <td>新增采购单、查看采购记录；采购单入库后自动增加库存</td>
        </tr>
        <tr>
            <td>库存管理</td>
            <td>物品入库、库存信息查询展示（低于安全库存自动标红提示）</td>
        </tr>
        <tr>
            <td>领用管理</td>
            <td>员工提交物品领用申请、查看自己的申请记录</td>
        </tr>
        <tr>
            <td>审批管理</td>
            <td>管理人员对领用申请执行同意或驳回；同意时自动扣减库存</td>
        </tr>
        </tbody>
    </table>
    <p style="color:#6b7280;font-size:13px;margin:14px 0 0">
        提示：不同角色仅显示其权限范围内的模块菜单，无权限访问将被拦截。
    </p>
</div>
</body>
</html>
