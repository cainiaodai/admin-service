package org.demo.admin.servlet.group;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.dto.ResponseData;
import org.demo.admin.dto.request.group.UpdateGroupPermissionDTO;
import org.demo.admin.enums.BusinessCodeEnum;
import org.demo.admin.exception.BusinessException;
import org.demo.admin.service.GroupService;

import java.io.IOException;
import java.io.Writer;

@WebServlet(name="updateGroupPermission",value = "/api/v1/group/permission/update")
public class UpdateGroupPermission extends HttpServlet {
    private GroupService groupService;
    private ObjectMapper jsonMapper;

    @Override
    public void init() throws ServletException {
        this.groupService = new GroupService((SqlSessionFactory) getServletContext().getAttribute("sqlSessionFactory"));
        this.jsonMapper = (ObjectMapper) getServletContext().getAttribute("jsonMapper");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ResponseData<Object> responseData = new ResponseData<>();
        Writer out = resp.getWriter();

        try{
            UpdateGroupPermissionDTO requestData = jsonMapper.readValue(req.getInputStream(), UpdateGroupPermissionDTO.class);
            groupService.updateGroupPermissionByGroupId(req.getSession(false),requestData);
            responseData.setCode(BusinessCodeEnum.SUCCESS.getCode());
            responseData.setMessage(BusinessCodeEnum.SUCCESS.getDescription());
            responseData.setDatas(  null );
            resp.setStatus(HttpServletResponse.SC_OK);
        } catch (JacksonException e){
            // 业务错误
            responseData.setCode(BusinessCodeEnum.PARAM_ERROR.getCode());
            responseData.setMessage(BusinessCodeEnum.PARAM_ERROR.getDescription());
            responseData.setDatas( null );
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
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
    }
}
