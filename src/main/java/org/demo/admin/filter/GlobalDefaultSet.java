package org.demo.admin.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * GlobalDefaultSet 是一个全局默认设置的拦截器<br/>
 * 作用:
 * 1、设置全局默认字符编码
 * 2、设置全局默认响应类型
 * 3、拦截除POST以外的所有方法
 */
public class GlobalDefaultSet extends HttpFilter {
    private String encoding;
    private String contentType;
    @Override
    public void init() throws ServletException {
        this.encoding = getInitParameter("encoding");
        this.contentType = getInitParameter("contentType");
    }

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        // 设置默认字符编码
        req.setCharacterEncoding(this.encoding);
        res.setCharacterEncoding(this.encoding);
        // 设置默认响应类型
        res.setContentType(this.contentType);
        // 只允许POST方法
        if ( req.getMethod().equals("POST")) {
            // Filter 直接放行
            chain.doFilter(req, res);
        }else{
            res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    public void destroy() {
        super.destroy();
    }
}
