<%@ include file="/common/taglib.jsp" %>
<%-- 领用管理：领用申请记录列表（【精简改造】状态只保留 待审批/已通过/已驳回） --%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>领用申请记录</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="panel">
    <h3 class="panel-title">领用申请记录</h3>

    <form class="search-bar" action="${pageContext.request.contextPath}/apply/list" method="post">
        <input type="text" name="keyword" value="${keyword}" placeholder="申请单号 / 申请人">
        <select name="status">
            <option value="">全部状态</option>
            <option value="0" ${status eq 0 ? 'selected' : ''}>待审批</option>
            <option value="1" ${status eq 1 ? 'selected' : ''}>已通过</option>
            <option value="2" ${status eq 2 ? 'selected' : ''}>已驳回</option>
        </select>
        <button class="btn" type="submit">查询</button>
        <a class="btn btn-default" href="${pageContext.request.contextPath}/apply/list">重置</a>
        <a class="btn btn-success" href="${pageContext.request.contextPath}/apply/toAdd">提交领用申请</a>
    </form>

    <table class="data-table">
        <thead>
        <tr>
            <th style="width:50px">ID</th>
            <th style="width:180px">申请单号</th>
            <th style="width:100px">申请人</th>
            <th style="width:110px">部门</th>
            <th style="width:110px">合计金额(元)</th>
            <th style="width:120px">当前状态</th>
            <th style="width:150px">申请时间</th>
            <th style="width:140px">操作</th>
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
                <td>
                    <c:choose>
                        <c:when test="${a.status eq 0}"><span class="tag tag-wait">待审批</span></c:when>
                        <c:when test="${a.status eq 1}"><span class="tag tag-ok">已通过</span></c:when>
                        <c:otherwise><span class="tag tag-reject">已驳回</span></c:otherwise>
                    </c:choose>
                </td>
                <td><fmt:formatDate value="${a.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                <td class="op">
                    <a href="${pageContext.request.contextPath}/apply/detail?id=${a.id}">查看详情</a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr><td colspan="8" style="text-align:center;color:#999">暂无领用申请记录</td></tr>
        </c:if>
        </tbody>
    </table>

    <%@ include file="/common/page.jsp" %>
</div>
</body>
</html>
