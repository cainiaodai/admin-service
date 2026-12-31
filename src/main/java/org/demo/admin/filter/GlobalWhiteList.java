package org.demo.admin.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class GlobalWhiteList extends HttpFilter {
    private String[] whiteList;
    @Override
    public void init(FilterConfig fc) throws ServletException {
        this.whiteList = java.util.Arrays.stream(fc.getInitParameter("whiteList").split(","))
                .map(String::trim).toArray(String[]::new);
    }

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        String requestURI = req.getRequestURI();

        for ( String uri : whiteList){
            if (requestURI.equals(uri)){
                chain.doFilter(req,res);
                break;
            }
        }

    }

    @Override
    public void destroy() {
        whiteList = null;
    }
}
