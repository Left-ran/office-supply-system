<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>${msgTitle}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="message-box">
    <h2>${msgTitle}</h2>
    <p>${msgContent}</p>
    <a class="btn" href="${pageContext.request.contextPath}${backUrl}">返回</a>
    <a class="btn btn-default" href="${pageContext.request.contextPath}/index">回到首页</a>
</div>
</body>
</html>
