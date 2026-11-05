<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
    首页框架页面（【精简改造】）
    只保留四个核心模块菜单：采购管理 / 库存管理 / 领用管理 / 审批管理
    顶部：固定蓝色导航栏（系统名称 + 当前账号 + 角色 + 部门 + 退出）
    左侧：按角色渲染对应模块菜单，点击项浅蓝高亮
    右侧：iframe 内容区
--%>
<c:if test="${empty sessionScope.loginUser}">
    <c:redirect url="login.jsp?msg=timeout"/>
</c:if>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>企业办公用品采购与领用管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%-- 顶部固定蓝色导航栏 --%>
<div class="layout-header">
    <div class="logo">办公用品采购与领用管理系统</div>
    <div class="user-info">
        <span>当前账号：${sessionScope.loginUser.username}</span>
        <span>角色：${sessionScope.loginUser.roleName}</span>
        <span>部门：${sessionScope.loginUser.deptName}</span>
        <a href="${pageContext.request.contextPath}/logout">退出登录</a>
    </div>
</div>

<div class="layout-body">
    <%-- 左侧菜单：只保留四个核心模块 --%>
    <div class="layout-side" id="sideMenu">
        <a href="${pageContext.request.contextPath}/index/welcome" target="mainFrame">首页看板</a>

        <%-- 【精简】采购管理：采购管理员 / 仓库管理员 / 系统管理员 --%>
        <c:if test="${sessionScope.loginUser.roleCode eq 'PURCH'
                    or sessionScope.loginUser.roleCode eq 'STOCK'
                    or sessionScope.loginUser.roleCode eq 'ADMIN'}">
            <div class="menu-group-title">采购管理</div>
            <a href="${pageContext.request.contextPath}/purchase/list" target="mainFrame">采购记录</a>
            <c:if test="${sessionScope.loginUser.roleCode eq 'PURCH'
                        or sessionScope.loginUser.roleCode eq 'ADMIN'}">
                <a href="${pageContext.request.contextPath}/purchase/toAdd" target="mainFrame">新增采购单</a>
            </c:if>
        </c:if>

        <%-- 【精简】库存管理：仓库管理员 / 采购管理员 / 系统管理员 --%>
        <c:if test="${sessionScope.loginUser.roleCode eq 'STOCK'
                    or sessionScope.loginUser.roleCode eq 'PURCH'
                    or sessionScope.loginUser.roleCode eq 'ADMIN'}">
            <div class="menu-group-title">库存管理</div>
            <a href="${pageContext.request.contextPath}/stock/list" target="mainFrame">库存信息查询</a>
            <c:if test="${sessionScope.loginUser.roleCode eq 'STOCK'
                        or sessionScope.loginUser.roleCode eq 'ADMIN'}">
                <a href="${pageContext.request.contextPath}/stock/toInbound" target="mainFrame">物品入库</a>
            </c:if>
        </c:if>

        <%-- 【精简】领用管理：所有角色都能提交与查看 --%>
        <div class="menu-group-title">领用管理</div>
        <a href="${pageContext.request.contextPath}/apply/list" target="mainFrame">领用申请记录</a>
        <a href="${pageContext.request.contextPath}/apply/toAdd" target="mainFrame">提交领用申请</a>

        <%-- 【精简】审批管理：管理人员（部门主管 / 采购管理员 / 系统管理员） --%>
        <c:if test="${sessionScope.loginUser.roleCode eq 'DEPT'
                    or sessionScope.loginUser.roleCode eq 'PURCH'
                    or sessionScope.loginUser.roleCode eq 'ADMIN'}">
            <div class="menu-group-title">审批管理</div>
            <a href="${pageContext.request.contextPath}/audit/list" target="mainFrame">领用申请审批</a>
        </c:if>
    </div>

    <%-- 右侧内容区 --%>
    <div class="layout-main">
        <iframe name="mainFrame" id="mainFrame"
                src="${pageContext.request.contextPath}/index/welcome"></iframe>
    </div>
</div>

<script>
    /**
     * 侧边菜单选中高亮：点击项加 active 类，其余取消
     */
    (function () {
        var menu = document.getElementById('sideMenu');
        if (!menu) {
            return;
        }
        var links = menu.querySelectorAll('a[target="mainFrame"]');
        for (var i = 0; i < links.length; i++) {
            links[i].addEventListener('click', function () {
                for (var j = 0; j < links.length; j++) {
                    links[j].classList.remove('active');
                }
                this.classList.add('active');
            });
        }
        if (links.length > 0) {
            links[0].classList.add('active');
        }
    })();
</script>
</body>
</html>

