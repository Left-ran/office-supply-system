<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>页面不存在</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="message-box">
    <h2>404 页面未找到</h2>
    <p>您访问的页面不存在或已被移除，请检查地址是否正确。</p>
    <a class="btn" href="${pageContext.request.contextPath}/index">回到首页</a>
</div>
</body>
</html>
