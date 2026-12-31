package org.demo.admin.servlet.user;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.dto.OnlineSessionDTO;
import org.demo.admin.dto.ResponseData;
import org.demo.admin.dto.request.user.TickOnlineUserDTO;
import org.demo.admin.enums.BusinessCodeEnum;
import org.demo.admin.exception.BusinessException;
import org.demo.admin.service.UserService;

import java.io.IOException;
import java.io.Writer;
import java.util.List;
import java.util.Map;

@WebServlet(name="tickOnlineUsers", value = "/api/v1/onlineUsers/kick")
public class TickOnlineUsers extends HttpServlet {
    private UserService userService;
    private ObjectMapper jsonMapper;

    @SuppressWarnings("unchecked")
    @Override
    public void init() throws ServletException {
        this.userService = new UserService((SqlSessionFactory) getServletContext().getAttribute("sqlSessionFactory"),
                (Map<String, OnlineSessionDTO>) getServletContext().getAttribute("onlineUsers"));
        this.jsonMapper = (ObjectMapper) getServletContext().getAttribute("jsonMapper");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ResponseData<List<OnlineSessionDTO>> responseData = new ResponseData<>();
        Writer out = resp.getWriter();

        try{
            TickOnlineUserDTO requestData = jsonMapper.readValue(req.getInputStream(),TickOnlineUserDTO.class);
            userService.kickOnlineUser(req.getSession(false),requestData);
            responseData.setCode(BusinessCodeEnum.SUCCESS.getCode());
            responseData.setMessage(BusinessCodeEnum.SUCCESS.getDescription());
            responseData.setDatas(null);
            resp.setStatus(HttpServletResponse.SC_OK);
        }catch (JacksonException e){
            responseData.setCode(BusinessCodeEnum.PARAM_ERROR.getCode());
            responseData.setMessage(BusinessCodeEnum.PARAM_ERROR.getDescription());
            responseData.setDatas( null );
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
        this.jsonMapper = null;
        this.userService = null;
    }
}
