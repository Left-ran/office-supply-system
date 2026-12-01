import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * HelloServlet 实验示例
 * <p>
 * 访问地址：http://localhost:8080/final%20assignment/hello?name=你的名字
 * <p>
 * 要点：
 * 1. 使用 @WebServlet("/hello") 注解注册，无需在 web.xml 中配置
 * 2. init / doGet / destroy 三个生命周期方法均打印控制台日志
 * 3. 读取 name 请求参数
 * 4. 设置 UTF-8 编码防止中文乱码
 * 5. 返回服务器时间与自定义文本
 * <p>
 * 【重要】本类放在默认包（根包）下，因此没有 package 声明。
 * 如果你的实验要求放在自定义包中，只需在首行加上 package 语句，
 * 并把文件移动到对应的目录即可，注解写法不需要改动。
 */
@WebServlet(name = "hello", urlPatterns = "/hello")
public class HelloServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Servlet 初始化时调用一次（第一次访问或容器启动时 load-on-startup）
     * 如果控制台没有打印这条日志，说明 Servlet 根本没有被容器加载/注册
     */
    @Override
    public void init() throws ServletException {
        super.init();
        System.out.println("[HelloServlet] init() 执行 —— Servlet 已初始化，实例："
                + this.hashCode());
        System.out.println("[HelloServlet] 映射地址：" + getServletContext().getContextPath()
                + "/hello");
    }

    /**
     * 处理 GET 请求
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ---------- 1. 设置编码，防止中文乱码 ----------
        // 请求编码：必须在第一次读取参数之前设置，否则 POST 中文参数会乱码
        request.setCharacterEncoding("UTF-8");
        // 响应编码 + 内容类型：设置后浏览器按 UTF-8 渲染，中文才不会显示为问号
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        System.out.println("[HelloServlet] doGet() 开始 —— 请求URI："
                + request.getRequestURI());

        // ---------- 2. 获取请求参数 ----------
        String name = request.getParameter("name");
        // 参数为空时给一个默认值，避免输出 null
        String displayName = (name == null || name.trim().isEmpty()) ? "未提供 name 参数" : name;

        System.out.println("[HelloServlet] doGet() 获取参数 name = " + name);

        // ---------- 3. 生成服务器时间 ----------
        String serverTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        // ---------- 4. 输出响应内容 ----------
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"zh-CN\">");
        out.println("<head>");
        out.println("    <meta charset=\"UTF-8\">");
        out.println("    <title>HelloServlet 实验</title>");
        out.println("    <style>");
        out.println("        body { font-family: 'Microsoft YaHei', sans-serif; background: #f5f7fa;");
        out.println("               margin: 0; padding: 40px; color: #1f2937; }");
        out.println("        .card { max-width: 720px; margin: 0 auto; background: #fff;");
        out.println("                border: 1px solid #e5e7eb; border-radius: 8px; padding: 24px;");
        out.println("                box-shadow: 0 2px 8px rgba(17,24,39,.06); }");
        out.println("        h1 { color: #1677ff; font-size: 28px; margin: 0 0 16px; }");
        out.println("        p  { font-size: 15px; line-height: 1.9; margin: 8px 0; }");
        out.println("        .label { color: #6b7280; }");
        out.println("        .value { color: #1677ff; font-weight: 600; }");
        out.println("    </style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class=\"card\">");
        out.println("    <h1>HelloServlet 运行成功</h1>");
        out.println("    <p><span class=\"label\">问候对象：</span>"
                + "<span class=\"value\">" + escapeHtml(displayName) + "</span></p>");
        out.println("    <p><span class=\"label\">服务器当前时间：</span>"
                + "<span class=\"value\">" + serverTime + "</span></p>");
        out.println("    <p><span class=\"label\">自定义文本：</span>"
                + "你好，" + escapeHtml(displayName) + "！这是来自 HelloServlet 的问候。</p>");
        out.println("    <p><span class=\"label\">请求地址：</span>"
                + escapeHtml(request.getRequestURI())
                + (request.getQueryString() == null ? "" : "?" + escapeHtml(request.getQueryString()))
                + "</p>");
        out.println("    <p><span class=\"label\">客户端 IP：</span>"
                + escapeHtml(request.getRemoteAddr()) + "</p>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
        out.flush();

        System.out.println("[HelloServlet] doGet() 结束 —— 已返回页面");
    }

    /**
     * 把 POST 请求也交给 doGet 处理，便于直接用表单或工具测试
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    /**
     * Servlet 销毁时调用（停止 Tomcat 或重新部署时）
     */
    @Override
    public void destroy() {
        System.out.println("[HelloServlet] destroy() 执行 —— Servlet 已销毁");
        super.destroy();
    }

    /**
     * 简单 HTML 转义，避免参数中的特殊字符破坏页面结构
     */
    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
