<%@ include file="/common/taglib.jsp" %>
<%-- 审批管理：待审批领用申请列表（【精简改造】合并原双 scope，单列表处理） --%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>领用申请审批</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="panel">
    <h3 class="panel-title">领用申请审批（待审批）</h3>

    <div class="alert alert-success">
        点击“审批处理”可对申请执行<b>同意</b>或<b>驳回</b>；同意后系统自动扣减库存，驳回则库存不变。
    </div>

    <form class="search-bar" action="${pageContext.request.contextPath}/audit/list" method="post">
        <input type="text" name="keyword" value="${keyword}" placeholder="申请单号 / 申请人">
        <button class="btn" type="submit">查询</button>
        <a class="btn btn-default" href="${pageContext.request.contextPath}/audit/list">重置</a>
    </form>

    <table class="data-table">
        <thead>
        <tr>
            <th style="width:50px">ID</th>
            <th style="width:180px">申请单号</th>
            <th style="width:100px">申请人</th>
            <th style="width:110px">部门</th>
            <th style="width:110px">合计金额(元)</th>
            <th>申请事由</th>
            <th style="width:150px">申请时间</th>
            <th style="width:110px">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="a">
            <tr>
                <td>${a.id}</td>
                <td>${a.applyNo}</td>
                <td>${a.applyUserName}</td>
                <td>${a.deptName}</td>
                <td><fmt:formatNumber value="${a.totalAmount}" pattern="0.00"/></td>
                <td>${empty a.reason ? '-' : a.reason}</td>
                <td><fmt:formatDate value="${a.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                <td class="op">
                    <a href="${pageContext.request.contextPath}/audit/detail?id=${a.id}">审批处理</a>
                </td>
            </tr>
        </c:forEach>

        <c:if test="${empty page.list}">
            <tr><td colspan="8" style="text-align:center;color:#999">当前没有待审批的领用申请</td></tr>
        </c:if>
        </tbody>
    </table>

    <%@ include file="/common/page.jsp" %>
</div>
</body>
</html>
