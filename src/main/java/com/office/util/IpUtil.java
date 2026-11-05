package com.office.util;

import javax.servlet.http.HttpServletRequest;

/**
 * IP 工具类
 * 用于操作日志记录客户端 IP（兼容 Nginx 等代理场景）
 */
public class IpUtil {

    private static final String UNKNOWN = "unknown";

    /**
     * 获取客户端真实 IP
     */
    public static String getIp(HttpServletRequest request) {
        if (request == null) {
            return UNKNOWN;
        }
        String ip = request.getHeader("X-Forwarded-For");
        if (isInvalid(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (isInvalid(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (isInvalid(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (isInvalid(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多级代理时取第一个非 unknown 的地址
        if (ip != null && ip.contains(",")) {
            String[] arr = ip.split(",");
            for (String s : arr) {
                if (!isInvalid(s)) {
                    ip = s.trim();
                    break;
                }
            }
        }
        // 本机访问时 0:0:0:0:0:0:0:1 转为 127.0.0.1
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip == null ? UNKNOWN : ip;
    }

    private static boolean isInvalid(String ip) {
        return ip == null || ip.length() == 0 || UNKNOWN.equalsIgnoreCase(ip);
    }
}
