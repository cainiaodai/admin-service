package org.demo.admin.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.demo.admin.dto.ResponseData;
import org.demo.admin.enums.BusinessCodeEnum;

import java.io.IOException;
import java.io.Writer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class GlobalIdentityAuthentication extends HttpFilter {
    private Set<String> passwordAuthentication;
    private ObjectMapper jsonMapper;
    @Override
    public void init() throws ServletException {
        jsonMapper =(ObjectMapper) getServletContext().getAttribute("jsonMapper");
        String list = getInitParameter("passwordAuthentication");
        this.passwordAuthentication = new HashSet<>(Arrays.asList(list.split(",")));

    }

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        ResponseData<Object> responseData = new ResponseData<>();
        Writer out =res.getWriter();
        boolean flag = false;

        // 判断请求的 uri 是否在 globalPasswordAuthentication 范围内
        for (String list : passwordAuthentication){
            if (req.getRequestURI().equals(list)){
                flag = true;
                break;
            }
        }

        if (flag){
            // 如果请求的 uri 在 passwordAuthentication 范围内，则放行
            chain.doFilter(req,res);
        }else {
            // 如果请求的 uri 不在 passwordAuthentication 范围内
            HttpSession session = req.getSession(false);
            // sessionId 正常，则放行
            if (session != null && !((String)session.getAttribute("userName")).isEmpty() ){
                chain.doFilter(req,res);
            }else {
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                responseData.setCode(BusinessCodeEnum.UNAUTHORIZED.getCode());
                responseData.setMessage(BusinessCodeEnum.UNAUTHORIZED.getDescription());
                responseData.setDatas(null);
                out.write(jsonMapper.writeValueAsString(responseData));
            }
            //chain.doFilter(req,res);
        }
    }

    @Override
    public void destroy() {
        this.passwordAuthentication = null;
        this.jsonMapper = null;
    }
}
