package org.demo.admin.servlet.auth;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.dto.request.auth.LoginDTO;
import org.demo.admin.dto.ResponseData;
import org.demo.admin.dto.response.UserListDTO;
import org.demo.admin.enums.BusinessCodeEnum;
import org.demo.admin.exception.BusinessException;
import org.demo.admin.service.AuthService;

import java.io.IOException;
import java.io.Writer;

/**
 * API Interface : /api/v1/auth/login
 * HTTP Method   : POST
 * Description   : 该 Servlet 实现 账户登陆 操作
 */
@WebServlet(name = "login",value = "/api/v1/auth/login")
public class Login extends HttpServlet {
    private AuthService authService;
    private ObjectMapper jsonMapper;

    @Override
    public void init() throws ServletException {
        this.authService = new AuthService((SqlSessionFactory) getServletContext().getAttribute("sqlSessionFactory"), getServletContext());
        this.jsonMapper = (ObjectMapper) getServletContext().getAttribute("jsonMapper");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ResponseData<UserListDTO> responseData = new ResponseData<>();
        Writer out = resp.getWriter();
        LoginDTO requestData;


        // 反序列化
        try {
            requestData = jsonMapper.readValue(req.getInputStream(), LoginDTO.class);
        }catch (JacksonException e){
            responseData.setCode(BusinessCodeEnum.PARAM_ERROR.getCode());
            responseData.setMessage(BusinessCodeEnum.PARAM_ERROR.getDescription());
            responseData.setDatas( null );
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.write(jsonMapper.writeValueAsString(responseData));
            return;
        }

        try{
            // 执行操作
            responseData.setCode(BusinessCodeEnum.SUCCESS.getCode());
            responseData.setMessage(BusinessCodeEnum.SUCCESS.getDescription());
            responseData.setDatas( authService.login(req,requestData) );
            resp.setStatus(HttpServletResponse.SC_OK);
        }catch (BusinessException e){
            // 业务错误
            responseData.setCode(e.getCode());
            responseData.setMessage(e.getMessage());
            responseData.setDatas( null );
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }catch (PersistenceException e){
            // 数据库错误
            responseData.setCode(BusinessCodeEnum.DB_ERROR.getCode());
            responseData.setMessage(BusinessCodeEnum.DB_ERROR.getDescription());
            responseData.setDatas( null );
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }catch (Exception e){
            // 未知错误
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }finally {
            // 返回响应
            out.write(jsonMapper.writeValueAsString(responseData));
        }


    }

    @Override
    public void destroy() {
        this.authService = null;
        this.jsonMapper = null;
    }
}
