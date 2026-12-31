package org.demo.admin.servlet.group;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.dto.ResponseData;
import org.demo.admin.dto.response.UserListDTO;
import org.demo.admin.enums.BusinessCodeEnum;
import org.demo.admin.exception.BusinessException;
import org.demo.admin.service.GroupService;

import java.io.IOException;
import java.io.Writer;
import java.util.List;

@WebServlet(name="queryInsideGroupMember", value = "/api/v1/group/member/insideList")
public class QueryInsideGroupMember extends HttpServlet {
    private SqlSessionFactory sqlSessionFactory;
    private GroupService groupService;
    private ObjectMapper jsonMapper;

    @Override
    public void init() throws ServletException {
        this.sqlSessionFactory = (SqlSessionFactory) getServletContext().getAttribute("sqlSessionFactory");
        this.groupService = new GroupService(this.sqlSessionFactory);
        this.jsonMapper = (ObjectMapper) getServletContext().getAttribute("jsonMapper");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ResponseData<List<UserListDTO> > responseData = new ResponseData<>();
        Writer out = resp.getWriter();

        try{
            responseData.setCode(BusinessCodeEnum.SUCCESS.getCode());
            responseData.setMessage(BusinessCodeEnum.SUCCESS.getDescription());
            responseData.setDatas( this.groupService.queryInsideGroupMember());
            resp.setStatus(HttpServletResponse.SC_OK);
        }catch (BusinessException e){
            responseData.setCode(e.getCode());
            responseData.setMessage(e.getMessage());
            responseData.setDatas( null );
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }catch (Exception e){
            responseData.setCode(BusinessCodeEnum.DB_ERROR.getCode());
            responseData.setMessage(BusinessCodeEnum.DB_ERROR.getDescription());
            responseData.setDatas( null );
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }finally {
            out.write(jsonMapper.writeValueAsString(responseData));
        }

    }

    @Override
    public void destroy() {
        this.jsonMapper = null;
        this.groupService = null;
        this.sqlSessionFactory = null;
    }
}
