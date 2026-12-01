<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
    首页 index.jsp（农夫山泉官网式布局）
    ============================================================
    【本次重构要点】
      1. 首行 page 指令 + head 内 meta charset，双重保证中文不乱码
      2. 导航栏直接写在 <body> 内部，不再用 include 放在 DOCTYPE 之前
         （那样会产出非法 HTML，浏览器进入怪异模式导致排版混乱）
      3. 全站样式内嵌在本页 <style> 中，不依赖任何外部 CSS 文件
      4. 已移除旧的「当前页面」iframe 模块，页面只保留 Banner + 四大功能卡片
      5. 所有跳转一律指向 Servlet 路径，由 Servlet 转发 JSP 视图
         禁止写 xxx.jsp，否则会命中 Servlet 的 /* 映射并报
         “请求的方法不存在：xxx.jsp”
    ============================================================
    页面结构：顶部固定导航 → Banner → 四大功能卡片 → 页脚
--%>
<c:if test="${empty sessionScope.loginUser}">
    <c:redirect url="/login.jsp?msg=timeout"/>
</c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>办公用品采购与领用管理系统</title>
    <style>
        /* ==========================================================
           全局重置与主题变量
           背景 #f5f7fa / 白卡片 / 深蓝主色 #163a70（与登录页一致）
           ========================================================== */
        :root {
            --primary: #163a70;
            --primary-dark: #0f2b56;
            --primary-light: #eef3fa;
            --border: #dfe3e8;
            --border-light: #eef1f5;
            --bg: #f5f7fa;
            --text-main: #163a70;
            --text-body: #374151;
            --text-muted: #8c93a1;
            --nav-h: 62px;
        }

        * {
            box-sizing: border-box;
        }

        html, body {
            margin: 0;
            padding: 0;
        }

        body {
            font-family: "Microsoft YaHei", "微软雅黑", "PingFang SC",
                         "Helvetica Neue", Arial, sans-serif;
            font-size: 15px;
            line-height: 1.8;
            color: var(--text-body);
            background: var(--bg);
            /* 顶部导航固定，给 body 留出高度，避免内容被遮挡 */
            padding-top: var(--nav-h);
            -webkit-font-smoothing: antialiased;
        }

        /* ---------- 清除 a 标签默认蓝色与下划线 ---------- */
        a {
            color: var(--text-muted);
            text-decoration: none;
            transition: color .18s ease, background-color .18s ease,
                        border-color .18s ease, box-shadow .18s ease;
        }

        a:hover {
            color: var(--primary);
            text-decoration: none;
        }

        /* ==========================================================
           顶部固定横向导航栏
           ========================================================== */
        .topnav {
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            z-index: 999;
            height: var(--nav-h);
            background: var(--primary);
            box-shadow: 0 2px 12px rgba(22, 58, 112, .18);
        }

        .topnav-inner {
            max-width: 1200px;
            margin: 0 auto;
            height: 100%;
            padding: 0 24px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 24px;
        }

        /* 左侧系统名称 */
        .topnav-logo {
            flex: 0 0 auto;
            color: #ffffff;
            font-size: 17px;
            font-weight: 700;
            letter-spacing: .5px;
            white-space: nowrap;
        }

        .topnav-logo:hover {
            color: #ffffff;
        }

        /* 右侧横向菜单 */
        .topnav-menu {
            flex: 1 1 auto;
            display: flex;
            align-items: center;
            justify-content: flex-end;
            gap: 4px;
            overflow-x: auto;
        }

        .topnav-menu a {
            position: relative;
            display: block;
            padding: 9px 16px;
            border-radius: 6px;
            color: rgba(255, 255, 255, .9);
            font-size: 15px;
            white-space: nowrap;
        }

        /* hover：底色轻微变化 + 底部下划线 */
        .topnav-menu a:hover {
            background: rgba(255, 255, 255, .13);
            color: #ffffff;
        }

        .topnav-menu a::after {
            content: "";
            position: absolute;
            left: 16px;
            right: 16px;
            bottom: 5px;
            height: 2px;
            background: transparent;
            transition: background-color .18s ease;
        }

        .topnav-menu a:hover::after {
            background: rgba(255, 255, 255, .85);
        }

        /* 当前页高亮：白底深蓝字 */
        .topnav-menu a.active {
            background: #ffffff;
            color: var(--primary);
            font-weight: 600;
        }

        .topnav-menu a.active::after {
            background: transparent;
        }

        /* 退出登录：描边按钮样式 */
        .topnav-menu a.nav-logout {
            margin-left: 10px;
            padding: 7px 15px;
            border: 1px solid rgba(255, 255, 255, .55);
            line-height: 1.4;
        }

        .topnav-menu a.nav-logout:hover {
            background: rgba(255, 255, 255, .16);
            border-color: #ffffff;
        }

        .topnav-menu a.nav-logout::after {
            display: none;
        }

        /* ==========================================================
           Banner 区域
           ========================================================== */
        .banner {
            position: relative;
            overflow: hidden;
            background: linear-gradient(135deg, #163a70 0%, #24549b 55%, #2f68b8 100%);
            color: #ffffff;
            padding: 86px 24px 92px;
        }

        /* 右上角淡色装饰圆，增加层次感（简约不花哨） */
        .banner::after {
            content: "";
            position: absolute;
            right: -140px;
            top: -120px;
            width: 460px;
            height: 460px;
            border-radius: 50%;
            background: rgba(255, 255, 255, .06);
            pointer-events: none;
        }

        .banner-inner {
            position: relative;
            z-index: 1;
            max-width: 1200px;
            margin: 0 auto;
        }

        .banner-title {
            margin: 0 0 18px;
            font-size: 38px;
            font-weight: 700;
            letter-spacing: 2px;
            line-height: 1.35;
            color: #ffffff;
        }

        .banner-sub {
            margin: 0 0 32px;
            max-width: 720px;
            font-size: 16px;
            line-height: 2;
            color: rgba(255, 255, 255, .87);
        }

        .banner-actions {
            display: flex;
            flex-wrap: wrap;
            gap: 14px;
        }

        /* ==========================================================
           按钮（与登录页风格统一：圆角 6px、深蓝底、hover 加深）
           ========================================================== */
        .btn {
            display: inline-block;
            height: 42px;
            padding: 0 22px;
            border: 1px solid var(--primary);
            border-radius: 6px;
            background: var(--primary);
            color: #ffffff;
            font-size: 15px;
            font-weight: 600;
            line-height: 40px;
            text-align: center;
            cursor: pointer;
        }

        .btn:hover {
            background: var(--primary-dark);
            border-color: var(--primary-dark);
            color: #ffffff;
            box-shadow: 0 6px 18px rgba(22, 58, 112, .24);
        }

        /* Banner 上的浅色按钮 */
        .btn-light {
            background: #ffffff;
            border-color: #ffffff;
            color: var(--primary);
        }

        .btn-light:hover {
            background: #eef3fa;
            border-color: #eef3fa;
            color: var(--primary-dark);
            box-shadow: 0 6px 18px rgba(0, 0, 0, .16);
        }

        /* Banner 上的描边按钮 */
        .btn-ghost {
            background: transparent;
            border-color: rgba(255, 255, 255, .65);
            color: #ffffff;
        }

        .btn-ghost:hover {
            background: rgba(255, 255, 255, .15);
            border-color: #ffffff;
            color: #ffffff;
            box-shadow: none;
        }

        /* ==========================================================
           主内容区
           ========================================================== */
        .main {
            max-width: 1200px;
            margin: 0 auto;
            padding: 72px 24px 48px;
        }

        /* 分区标题 */
        .section-head {
            margin-bottom: 30px;
        }

        .section-title {
            position: relative;
            margin: 0 0 12px;
            padding-bottom: 14px;
            font-size: 26px;
            font-weight: 700;
            letter-spacing: 1px;
            color: var(--text-main);
            line-height: 1.4;
        }

        /* 标题下方短横线装饰 */
        .section-title::after {
            content: "";
            position: absolute;
            left: 0;
            bottom: 0;
            width: 48px;
            height: 3px;
            background: var(--primary);
        }

        .section-desc {
            margin: 0;
            font-size: 14px;
            line-height: 1.9;
            color: var(--text-muted);
        }

        /* ---------- 四大功能卡片：flex 横向排列 ---------- */
        .card-row {
            display: flex;
            flex-wrap: wrap;
            gap: 26px;
        }

        .func-card {
            flex: 1 1 260px;
            display: flex;
            flex-direction: column;
            padding: 32px 28px 28px;
            background: #ffffff;
            border: 1px solid var(--border-light);
            border-radius: 12px;
            box-shadow: 0 4px 24px rgba(22, 58, 112, .07), 0 1px 4px rgba(22, 58, 112, .04);
            transition: box-shadow .2s ease, transform .2s ease, border-color .2s ease;
        }

        .func-card:hover {
            border-color: #c9d8ee;
            box-shadow: 0 12px 32px rgba(22, 58, 112, .14);
            transform: translateY(-4px);
        }

        /* 卡片序号图标 */
        .func-icon {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            width: 52px;
            height: 52px;
            margin-bottom: 18px;
            border-radius: 12px;
            background: var(--primary-light);
            color: var(--primary);
            font-size: 17px;
            font-weight: 700;
        }

        .func-title {
            margin: 0 0 12px;
            font-size: 20px;
            font-weight: 700;
            letter-spacing: .5px;
            color: var(--text-main);
            line-height: 1.5;
        }

        .func-text {
            margin: 0 0 18px;
            font-size: 14px;
            line-height: 1.95;
            color: var(--text-muted);
        }

        .func-list {
            flex: 1 1 auto;
            margin: 0 0 24px;
            padding: 0;
            list-style: none;
        }

        .func-list li {
            position: relative;
            padding-left: 18px;
            margin-bottom: 9px;
            font-size: 14px;
            line-height: 1.8;
            color: var(--text-body);
        }

        .func-list li::before {
            content: "";
            position: absolute;
            left: 0;
            top: 10px;
            width: 6px;
            height: 6px;
            border-radius: 50%;
            background: var(--primary);
            opacity: .5;
        }

        .func-card .btn {
            align-self: flex-start;
            height: 40px;
            line-height: 38px;
            font-size: 14px;
        }

        /* ==========================================================
           页脚
           ========================================================== */
        .footer {
            padding: 30px 24px 40px;
            border-top: 1px solid var(--border-light);
            background: #ffffff;
            text-align: center;
            font-size: 13px;
            line-height: 1.9;
            color: var(--text-muted);
        }

        /* ==========================================================
           小屏适配
           ========================================================== */
        @media (max-width: 900px) {
            .topnav {
                height: auto;
            }

            .topnav-inner {
                height: auto;
                padding: 10px 16px;
                flex-wrap: wrap;
                gap: 8px;
            }

            .topnav-menu {
                order: 3;
                width: 100%;
                justify-content: flex-start;
                gap: 0;
            }

            .topnav-menu a {
                padding: 8px 11px;
                font-size: 14px;
            }

            body {
                padding-top: 108px;
            }

            .banner {
                padding: 56px 20px 62px;
            }

            .banner-title {
                font-size: 25px;
                letter-spacing: 1px;
            }

            .main {
                padding: 44px 16px 32px;
            }

            .section-title {
                font-size: 21px;
            }

            .func-card {
                flex: 1 1 100%;
            }
        }
    </style>
</head>
<body>

<%-- ==================== 顶部固定横向导航栏 ==================== --%>
<header class="topnav">
    <div class="topnav-inner">
        <%-- 左侧系统名称：点击回首页看板（走 Servlet） --%>
        <a class="topnav-logo" href="${pageContext.request.contextPath}/index/welcome">
            办公用品采购与领用管理系统
        </a>

        <%-- 右侧横向菜单：全部指向 Servlet 路径，禁止写 .jsp --%>
        <nav class="topnav-menu">
            <a href="${pageContext.request.contextPath}/index/welcome">首页</a>

            <c:if test="${sessionScope.loginUser.roleCode eq 'PURCH'
                        or sessionScope.loginUser.roleCode eq 'STOCK'
                        or sessionScope.loginUser.roleCode eq 'ADMIN'}">
                <a href="${pageContext.request.contextPath}/purchase/list">采购管理</a>
            </c:if>

            <c:if test="${sessionScope.loginUser.roleCode eq 'STOCK'
                        or sessionScope.loginUser.roleCode eq 'PURCH'
                        or sessionScope.loginUser.roleCode eq 'ADMIN'}">
                <a href="${pageContext.request.contextPath}/stock/list">库存管理</a>
            </c:if>

            <a href="${pageContext.request.contextPath}/apply/list">领用管理</a>

            <c:if test="${sessionScope.loginUser.roleCode eq 'DEPT'
                        or sessionScope.loginUser.roleCode eq 'PURCH'
                        or sessionScope.loginUser.roleCode eq 'ADMIN'}">
                <a href="${pageContext.request.contextPath}/audit/list">审批管理</a>
            </c:if>

            <%-- 退出登录：LogoutServlet 跳回 login.jsp?msg=logout，提示"您已安全退出系统" --%>
            <a class="nav-logout" href="${pageContext.request.contextPath}/logout">退出登录</a>
        </nav>
    </div>
</header>

<%-- ==================== Banner 区域 ==================== --%>
<section class="banner">
    <div class="banner-inner">
        <h1 class="banner-title">办公用品采购与领用管理系统</h1>
        <p class="banner-sub">
            企业办公用品采购与领用管理平台，采购、库存、领用、审批全流程线上管理。
        </p>
        <div class="banner-actions">
            <a class="btn btn-light" href="${pageContext.request.contextPath}/apply/toAdd">
                提交领用申请
            </a>
            <a class="btn btn-ghost" href="${pageContext.request.contextPath}/index/welcome">
                查看首页看板
            </a>
        </div>
    </div>
</section>

<%-- ==================== 主内容区 ==================== --%>
<main class="main">
    <div class="section-head">
        <h2 class="section-title">功能模块</h2>
        <p class="section-desc">按角色展示可用模块，点击卡片底部按钮进入对应功能页面。</p>
    </div>

    <%-- 四大功能卡片：flex 横向排列 --%>
    <div class="card-row">

        <%-- 采购管理 --%>
        <c:if test="${sessionScope.loginUser.roleCode eq 'PURCH'
                    or sessionScope.loginUser.roleCode eq 'STOCK'
                    or sessionScope.loginUser.roleCode eq 'ADMIN'}">
            <article class="func-card">
                <span class="func-icon">01</span>
                <h3 class="func-title">采购管理</h3>
                <p class="func-text">
                    发起采购单、维护供应商信息，采购到货后由仓库执行入库，采购记录随时可查。
                </p>
                <ul class="func-list">
                    <li>新增采购单</li>
                    <li>查看采购记录</li>
                    <li>采购到货入库</li>
                </ul>
                <a class="btn" href="${pageContext.request.contextPath}/purchase/list">
                    进入采购管理
                </a>
            </article>
        </c:if>

        <%-- 库存管理 --%>
        <c:if test="${sessionScope.loginUser.roleCode eq 'STOCK'
                    or sessionScope.loginUser.roleCode eq 'PURCH'
                    or sessionScope.loginUser.roleCode eq 'ADMIN'}">
            <article class="func-card">
                <span class="func-icon">02</span>
                <h3 class="func-title">库存管理</h3>
                <p class="func-text">
                    维护物品库存台账，支持物品入库登记与库存信息查询，低库存自动标红预警。
                </p>
                <ul class="func-list">
                    <li>物品入库登记</li>
                    <li>库存信息查询</li>
                    <li>安全库存预警</li>
                </ul>
                <a class="btn" href="${pageContext.request.contextPath}/stock/list">
                    进入库存管理
                </a>
            </article>
        </c:if>

        <%-- 领用管理 --%>
        <article class="func-card">
            <span class="func-icon">03</span>
            <h3 class="func-title">领用管理</h3>
            <p class="func-text">
                员工在线提交办公用品领用申请并查看审批进度，领用记录完整保留、便于追溯。
            </p>
            <ul class="func-list">
                <li>提交领用申请</li>
                <li>查看领用记录</li>
                <li>审批进度跟踪</li>
            </ul>
            <a class="btn" href="${pageContext.request.contextPath}/apply/list">
                进入领用管理
            </a>
        </article>

        <%-- 审批管理 --%>
        <c:if test="${sessionScope.loginUser.roleCode eq 'DEPT'
                    or sessionScope.loginUser.roleCode eq 'PURCH'
                    or sessionScope.loginUser.roleCode eq 'ADMIN'}">
            <article class="func-card">
                <span class="func-icon">04</span>
                <h3 class="func-title">审批管理</h3>
                <p class="func-text">
                    管理人员对员工领用申请执行同意或驳回，同意后系统自动扣减库存。
                </p>
                <ul class="func-list">
                    <li>待审批列表</li>
                    <li>同意 / 驳回</li>
                    <li>自动扣减库存</li>
                </ul>
                <a class="btn" href="${pageContext.request.contextPath}/audit/list">
                    进入审批管理
                </a>
            </article>
        </c:if>
    </div>
</main>

<%-- ==================== 页脚 ==================== --%>
<footer class="footer">
    办公用品采购与领用管理系统 · 采购 / 库存 / 领用 / 审批 一体化管理
</footer>

</body>
</html>

