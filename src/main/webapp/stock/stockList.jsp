<%@ include file="/common/taglib.jsp" %>
<%-- 库存管理：库存信息查询展示（【精简改造】去掉安全库存设置功能，保留查询与预警标红） --%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${warningOnly ? '库存预警' : '库存信息查询'}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="panel">
    <h3 class="panel-title">${warningOnly ? '库存预警（库存低于安全阈值）' : '库存信息查询'}</h3>

    <form class="search-bar"
          action="${pageContext.request.contextPath}${warningOnly ? '/stock/warning' : '/stock/list'}"
          method="post">
        <input type="text" name="keyword" value="${keyword}" placeholder="物品编号 / 物品名称">
        <button class="btn" type="submit">查询</button>
        <a class="btn btn-default"
           href="${pageContext.request.contextPath}${warningOnly ? '/stock/warning' : '/stock/list'}">重置</a>

        <c:if test="${sessionScope.loginUser.roleCode eq 'STOCK' or sessionScope.loginUser.roleCode eq 'ADMIN'}">
            <a class="btn btn-success" href="${pageContext.request.contextPath}/stock/toInbound">物品入库</a>
        </c:if>

        <c:choose>
            <c:when test="${warningOnly}">
                <a class="btn btn-default" href="${pageContext.request.contextPath}/stock/list">查看全部库存</a>
            </c:when>
            <c:otherwise>
                <a class="btn btn-danger" href="${pageContext.request.contextPath}/stock/warning">只看预警物品</a>
            </c:otherwise>
        </c:choose>
    </form>

    <table class="data-table">
        <thead>
        <tr>
            <th style="width:50px">ID</th>
            <th style="width:100px">物品编号</th>
            <th>物品名称</th>
            <th style="width:110px">分类</th>
            <th style="width:90px">当前库存</th>
            <th style="width:90px">安全库存</th>
            <th style="width:70px">单位</th>
            <th style="width:110px">库存金额(元)</th>
            <th style="width:150px">最后更新时间</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.list}" var="s">
            <tr class="${s.warning ? 'warning-row' : ''}">
                <td>${s.id}</td>
                <td>${s.goodsNo}</td>
                <td>${s.goodsName}</td>
                <td>${s.typeName}</td>
                <td>
                    <b>${s.stockNum}</b>
                    <c:if test="${s.warning}">
                        <span class="warning-tag">预警</span>
                    </c:if>
                </td>
                <td>${s.safeStock}</td>
                <td>${s.unit}</td>
                <td>
                    <c:if test="${not empty s.price and not empty s.stockNum}">
                        <fmt:formatNumber value="${s.price * s.stockNum}" pattern="0.00"/>
                    </c:if>
                </td>
                <td><fmt:formatDate value="${s.updateTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr><td colspan="9" style="text-align:center;color:#999">
                <c:choose>
                    <c:when test="${warningOnly}">当前没有库存预警物品，库存状况良好</c:when>
                    <c:otherwise>暂无库存数据</c:otherwise>
                </c:choose>
            </td></tr>
        </c:if>
        </tbody>
    </table>

    <p style="color:#6b7280;font-size:13px;margin:14px 0 0">
        提示：当前库存低于安全库存的物品会整行标红并显示“预警”标签，请及时采购补货。
    </p>

    <%@ include file="/common/page.jsp" %>
</div>
</body>
</html>
