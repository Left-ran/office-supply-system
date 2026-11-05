package com.office.util;

/**
 * 请求上下文工具类
 * 使用 ThreadLocal 保存当前请求的客户端 IP，
 * 使 Service 层在写操作日志时不必层层传递 request 参数
 * <p>
 * 使用方式：EncodingFilter 中调用 setIp(...)，请求结束时调用 clear()
 */
public class RequestContext {

    private static final ThreadLocal<String> IP_HOLDER = new ThreadLocal<>();

    /**
     * 设置当前请求 IP
     */
    public static void setIp(String ip) {
        IP_HOLDER.set(ip);
    }

    /**
     * 获取当前请求 IP，未设置时返回 unknown
     */
    public static String getIp() {
        String ip = IP_HOLDER.get();
        return ip == null ? "unknown" : ip;
    }

    /**
     * 清理，防止线程复用导致 IP 串号
     */
    public static void clear() {
        IP_HOLDER.remove();
    }
}
