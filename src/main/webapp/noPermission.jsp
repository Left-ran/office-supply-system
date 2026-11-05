<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>无访问权限</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="message-box">
    <h2>无访问权限</h2>
    <p>您当前的角色没有访问该功能的权限，请联系系统管理员。<br>
        如需相应权限，请由系统管理员在【用户管理】中调整您的角色。</p>
    <a class="btn" href="${pageContext.request.contextPath}/index">回到首页</a>
</div>
</body>
</html>
