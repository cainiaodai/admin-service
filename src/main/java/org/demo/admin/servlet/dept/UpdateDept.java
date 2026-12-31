package org.demo.admin.servlet.dept;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.dto.request.dept.UpdateDeptDTO;
import org.demo.admin.dto.ResponseData;
import org.demo.admin.enums.BusinessCodeEnum;
import org.demo.admin.exception.BusinessException;
import org.demo.admin.service.DeptService;

import java.io.IOException;
import java.io.Writer;

@WebServlet(name="updateDept", value = "/api/v1/dept/update")
public class UpdateDept extends HttpServlet {
    private DeptService deptService;
    private ObjectMapper jsonMapper;

    @Override
    public void init() throws ServletException {
        this.deptService = new DeptService((SqlSessionFactory) getServletContext().getAttribute("sqlSessionFactory"));
        this.jsonMapper = (ObjectMapper) getServletContext().getAttribute("jsonMapper");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ResponseData<Object> responseData = new ResponseData<>();
        Writer out = resp.getWriter();

        try{
            UpdateDeptDTO requestData = jsonMapper.readValue(req.getInputStream(), UpdateDeptDTO.class);
            deptService.updateDept(req.getSession(false),requestData);
            responseData.setCode(BusinessCodeEnum.SUCCESS.getCode());
            responseData.setMessage(BusinessCodeEnum.SUCCESS.getDescription());
            responseData.setDatas(null);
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
        this.jsonMapper = null;
        this.deptService = null;
    }
}
