<%@ include file="/common/taglib.jsp" %>
<%-- 采购管理：采购记录列表（【精简改造】去掉审批环节，状态仅保留 待入库/已入库） --%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>采购记录</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="panel">
    <h3 class="panel-title">采购记录</h3>

    <form class="search-bar" action="${pageContext.request.contextPath}/purchase/list" method="post">
        <input type="text" name="keyword" value="${keyword}" placeholder="采购单号 / 供应商">
        <select name="status">
            <option value="">全部状态</option>
            <option value="0" ${status eq 0 ? 'selected' : ''}>待入库</option>
            <option value="3" ${status eq 3 ? 'selected' : ''}>已入库</option>
        </select>
        <button class="btn" type="submit">查询</button>
        <a class="btn btn-default" href="${pageContext.request.contextPath}/purchase/list">重置</a>
        <c:if test="${sessionScope.loginUser.roleCode eq 'PURCH' or sessionScope.loginUser.roleCode eq 'ADMIN'}">
            <a class="btn btn-success" href="${pageContext.request.contextPath}/purchase/toAdd">新增采购单</a>
        </c:if>
    </form>

    <table class="data-table">
        <thead>
        <tr>
            <th style="width:50px">ID</th>
            <th style="width:190px">采购单号</th>
            <th>供应商</th>
            <th style="width:110px">制单人</th>
            <th style="width:120px">采购金额(元)</th>
            <th style="width:120px">状态</th>
            <th style="width:150px">创建时间</th>
            <th style="width:200px">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="o">
            <tr>
                <td>${o.id}</td>
                <td>${o.orderNo}</td>
                <td>${o.supplierName}</td>
                <td>${o.applyUserName}</td>
                <td><fmt:formatNumber value="${o.totalAmount}" pattern="0.00"/></td>
                <td>
                    <c:choose>
                        <c:when test="${o.status eq 0}"><span class="tag tag-wait">待入库</span></c:when>
                        <c:otherwise><span class="tag tag-ok">已入库</span></c:otherwise>
                    </c:choose>
                </td>
                <td><fmt:formatDate value="${o.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                <td class="op">
                    <a href="${pageContext.request.contextPath}/purchase/detail?id=${o.id}">查看详情</a>
                    <c:if test="${o.status eq 0 and (sessionScope.loginUser.roleCode eq 'STOCK'
                                or sessionScope.loginUser.roleCode eq 'ADMIN')}">
                        <a href="${pageContext.request.contextPath}/purchase/inbound?id=${o.id}"
                           onclick="return confirm('确认该采购单已到货并执行入库？入库后库存将增加。');">入库</a>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr><td colspan="8" style="text-align:center;color:#999">暂无采购记录</td></tr>
        </c:if>
        </tbody>
    </table>

    <p style="color:#6b7280;font-size:13px;margin:14px 0 0">
        提示：采购单新增后即为“待入库”，由仓库管理员执行入库后状态变为“已入库”并自动增加库存。
    </p>

    <%@ include file="/common/page.jsp" %>
</div>
</body>
</html>
