package org.demo.admin.common;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 客户端信息解析工具类
 * 功能：
 *   1. 解析浏览器类型及版本（Chrome / Edge / Firefox / Safari / Opera / IE / 微信内置浏览器）
 *   2. 识别非浏览器客户端（curl / wget / Postman / Python / Java / Go 脚本等）
 *   3. 获取客户端真实 IP（兼容 nginx 反向代理的 X-Forwarded-For）
 *
 * 注意：User-Agent 可伪造，本类仅用于审计日志、在线用户展示、辅助风控，
 *      不能作为安全策略的唯一依据。
 *
 * ★ Tomcat 9 及以下版本请将 jakarta.servlet 改为 javax.servlet
 */
public class ClientInfoUtils {

    private ClientInfoUtils() {}

    /* ================= 对外入口 ================= */

    /**
     * 综合解析客户端：工具/脚本优先，其次浏览器，最后未知。
     * 登录日志、在线用户信息展示用这个。
     *
     * @param ua User-Agent 请求头（可为 null）
     */
    public static String parseClient(String ua) {
        if (ua == null || ua.isEmpty()) {
            return "未知客户端";   // 浏览器必带 UA，缺失本身是强信号
        }
        String s = ua.toLowerCase();

        /* ---- 命令行工具 / 脚本客户端 ---- */
        if (s.startsWith("curl/"))               return "curl";
        if (s.startsWith("wget/"))                 return "wget";
        if (s.startsWith("httpie/"))             return "HTTPie";
        if (s.startsWith("postmanruntime/"))     return "Postman";
        if (s.startsWith("insomnia/"))             return "Insomnia";
        if (s.startsWith("python-requests/"))      return "Python requests";
        if (s.startsWith("python-urllib/"))        return "Python urllib";
        if (s.startsWith("apache-httpclient/"))    return "Java HttpClient";
        if (s.startsWith("okhttp/"))               return "Java OkHttp";
        if (s.startsWith("java/"))                 return "Java 程序";
        if (s.startsWith("go-http-client/"))       return "Go 程序";
        if (s.startsWith("node-fetch/") || s.startsWith("axios/") || s.equals("node"))
            return "Node 脚本";

        /* ---- 浏览器 ---- */
        return parseBrowser(s);
    }

    /**
     * 仅从 UA 解析浏览器名称+主版本号。
     * ★ 判断顺序不可乱：Edge/Opera 的 UA 里包含 Chrome，Chrome 的 UA 里包含 Safari 字样
     */
    public static String parseBrowser(String ua) {
        if (ua == null || ua.isEmpty()) return "未知浏览器";
        String s = ua.toLowerCase();

        if (s.contains("edg/") || s.contains("edge/"))   return "Edge "       + version(s, "edg/");
        if (s.contains("opr/") || s.contains("opera/"))    return "Opera "      + version(s, "opr/");
        if (s.contains("micromessenger/"))               return "微信内置浏览器 " + version(s, "micromessenger/");
        if (s.contains("chrome/"))                       return "Chrome "      + version(s, "chrome/");
        if (s.contains("firefox/"))                      return "Firefox "     + version(s, "firefox/");
        if (s.contains("msie ") || s.contains("trident/")) return "IE";
        if (s.contains("safari/") && s.contains("version/"))
            return "Safari "      + version(s, "version/");
        return "其他浏览器";
    }

    /**
     * 是否为可疑的非浏览器客户端（工具/脚本/缺失 UA）
     * 可用于登录日志打标或风控告警，勿单独作为拦截依据
     */
    public static boolean isLikelyScript(String ua) {
        if (ua == null || ua.isEmpty()) return true;
        String s = ua.toLowerCase();
        return s.startsWith("curl/") || s.startsWith("wget/")
                || s.startsWith("python-") || s.startsWith("apache-httpclient/")
                || s.startsWith("okhttp/") || s.startsWith("java/")
                || s.startsWith("go-http-client/") || s.startsWith("postmanruntime/")
                || s.startsWith("node") || s.startsWith("axios/");
    }

    /* ================= HTTP 便捷方法 ================= */

    /** 读取 User-Agent 请求头，永不返回 null */
    public static String getUserAgent(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        return ua == null ? "" : ua.trim();
    }

    /**
     * 获取客户端真实 IP：优先取反向代理透传的 X-Forwarded-For，
     * 直连（无代理）时回退到 request.getRemoteAddr()
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            // 多级代理时格式为 "client, proxy1, proxy2"，取第一个
            int comma = ip.indexOf(',');
            return (comma > 0 ? ip.substring(0, comma) : ip).trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip.trim();
        }
        return request.getRemoteAddr();
    }

    /* ================= 内部工具 ================= */

    /** 从 UA 中提取某 key 后的版本号主版本，如 "edg/131.0.0.0" → "131" */
    private static String version(String ua, String key) {
        int i = ua.indexOf(key);
        if (i < 0) return "";
        int start = i + key.length();
        int end = ua.indexOf(' ', start);
        String ver = end < 0 ? ua.substring(start) : ua.substring(start, end);
        int dot = ver.indexOf('.');
        return dot > 0 ? ver.substring(0, dot) : ver;
    }
}
/*
// 登录成功 / 写登录日志时
String ua  = ClientInfoUtils.getUserAgent(request);
loginLog.setClient(ClientInfoUtils.parseClient(ua));   // "Chrome 131" / "curl" / "Postman"
        loginLog.setIp(ClientInfoUtils.getClientIp(request));

// 登记在线用户时
OnlineUser u = new OnlineUser();
u.setBrowser(ClientInfoUtils.parseClient(ua));
        u.setIp(ClientInfoUtils.getClientIp(request));
        OnlineUserService.add(session.getId(), u);
 */