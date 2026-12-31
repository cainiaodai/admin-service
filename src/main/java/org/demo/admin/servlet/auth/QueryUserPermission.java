package org.demo.admin.servlet.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.dto.ResponseData;
import org.demo.admin.enums.BusinessCodeEnum;
import org.demo.admin.service.AuthService;

import java.io.IOException;
import java.io.Writer;

@WebServlet(name="getUserPermission", value = "/api/v1/auth/rbac")
public class QueryUserPermission extends HttpServlet {
    private ObjectMapper jsonMapper;
    private AuthService authService;
    @Override
    public void init() throws ServletException {
        this.jsonMapper = (ObjectMapper) getServletContext().getAttribute("jsonMapper");
        this.authService = new AuthService((SqlSessionFactory) getServletContext().getAttribute("sqlSessionFactory"), getServletContext());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Writer out = resp.getWriter();
        ResponseData<String[]> responseData = new ResponseData<>();
        responseData.setCode(BusinessCodeEnum.SUCCESS.getCode());
        responseData.setMessage(BusinessCodeEnum.SUCCESS.getDescription());
        responseData.setDatas(this.authService.queryRBACPermission(req.getSession(false)));
        out.write(jsonMapper.writeValueAsString(responseData));
    }

    @Override
    public void destroy() {
        this.authService = null;
        this.jsonMapper = null;
    }
}
