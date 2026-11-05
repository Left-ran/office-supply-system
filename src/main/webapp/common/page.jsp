<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
    公共分页条片段
    使用前需在页面中通过 <%@ include file="/common/page.jsp" %> 引入
    依赖 request 中的 page 对象（PageUtil）与 queryString（保留查询条件）
    各模块 Servlet 会把查询条件拼成 queryString 放入 request
--%>
<c:if test="${not empty page}">
    <div class="pagination">
        <span class="total">共 ${page.totalCount} 条，第 ${page.pageNum}/${page.totalPage} 页</span>

        <%-- 上一页 --%>
        <c:choose>
            <c:when test="${page.hasPrev}">
                <a href="${pageContext.request.contextPath}${pageUrl}?pageNum=${page.pageNum - 1}&pageSize=${page.pageSize}${queryString}">上一页</a>
            </c:when>
            <c:otherwise>
                <span class="page-num disabled">上一页</span>
            </c:otherwise>
        </c:choose>

        <%-- 页码 --%>
        <c:forEach items="${page.pageNumbers}" var="num">
            <c:choose>
                <c:when test="${num eq page.pageNum}">
                    <span class="page-num current">${num}</span>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}${pageUrl}?pageNum=${num}&pageSize=${page.pageSize}${queryString}">${num}</a>
                </c:otherwise>
            </c:choose>
        </c:forEach>

        <%-- 下一页 --%>
        <c:choose>
            <c:when test="${page.hasNext}">
                <a href="${pageContext.request.contextPath}${pageUrl}?pageNum=${page.pageNum + 1}&pageSize=${page.pageSize}${queryString}">下一页</a>
            </c:when>
            <c:otherwise>
                <span class="page-num disabled">下一页</span>
            </c:otherwise>
        </c:choose>
    </div>
</c:if>
