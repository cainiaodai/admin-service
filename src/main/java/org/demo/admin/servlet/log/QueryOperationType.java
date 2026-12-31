package org.demo.admin.servlet.log;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.dto.ResponseData;
import org.demo.admin.entity.BusinessLogOperationType;
import org.demo.admin.enums.BusinessCodeEnum;
import org.demo.admin.exception.BusinessException;
import org.demo.admin.service.BusinessLogService;

import java.io.IOException;
import java.io.Writer;
import java.util.List;

@WebServlet(name = "queryLogOperationType",value = "/api/v1/log/operationType/query")
public class QueryOperationType extends HttpServlet {
    private BusinessLogService businessLogService;
    private ObjectMapper jsonMapper;

    @Override
    public void init() throws ServletException {
        this.businessLogService = new BusinessLogService((SqlSessionFactory) getServletContext().getAttribute("sqlSessionFactory"));
        this.jsonMapper = (ObjectMapper) getServletContext().getAttribute("jsonMapper");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ResponseData<List<BusinessLogOperationType>> responseData = new ResponseData<>();
        Writer out = resp.getWriter();

        try{
            // 执行操作
            responseData.setCode(BusinessCodeEnum.SUCCESS.getCode());
            responseData.setMessage(BusinessCodeEnum.SUCCESS.getDescription());
            responseData.setDatas( businessLogService.queryAuditOperationType());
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
        this.businessLogService = null;
    }
}
