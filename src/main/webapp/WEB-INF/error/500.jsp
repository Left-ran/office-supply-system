<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>系统异常</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="message-box">
    <h2>系统处理异常</h2>
    <p>系统遇到一个异常，请稍后重试或联系系统管理员。<br>
        如为数据库连接问题，请检查 druid.properties 配置与 MySQL 服务状态。</p>
    <a class="btn" href="${pageContext.request.contextPath}/index">回到首页</a>
</div>
</body>
</html>
