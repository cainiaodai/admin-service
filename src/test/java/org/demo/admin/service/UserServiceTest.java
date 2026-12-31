package org.demo.admin.service;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.config.AccountInit;
import org.demo.admin.dto.request.user.*;
import org.demo.admin.dto.ResponseData;
import org.demo.admin.dto.response.UserListDTO;
import org.demo.admin.enums.BusinessCodeEnum;
import org.demo.admin.exception.BusinessException;
import org.junit.jupiter.api.*;

import java.util.List;

public class UserServiceTest {
    private static SqlSessionFactory factory;
    private static UserService userService;
    private static ObjectMapper jsonMapper;
    private CreateUserDTO requestData;
    private DeleteUserDTO deleteUserDTO;
    private EnableUserDTO enableUserDTO;
    private DisableUserDTO disableUserDTO;
    private UnlockUserDTO unlockUserDTO;
    private ResetPasswordDTO resetPasswordDTP;
    private UpdateUserDetailDTO updateUserDetailDTO;
    private ResponseData<Object> responseData;
    /**
     * 模拟 ServletContextListener 的初始化：整个测试过程只建一次工厂
     */
    @BeforeAll //整个测试类只跑一次，最先执行（类级初始化）
    static void init() {
        factory = AccountInit.getFactory();
        userService = new UserService(factory);
        jsonMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        System.out.println("====================================== 单元测试(UserService.java) ======================================\n");
    }

    @BeforeEach //每个测试方法跑之前执行一次（方法级准备）
    void setUp() {
        requestData = new CreateUserDTO();
        this.deleteUserDTO = new DeleteUserDTO();
        this.enableUserDTO = new EnableUserDTO();
        this.disableUserDTO = new DisableUserDTO();
        this.unlockUserDTO = new UnlockUserDTO();
        this.resetPasswordDTP = new ResetPasswordDTO();
        this.updateUserDetailDTO = new UpdateUserDetailDTO();
    }


    @AfterEach //每个测试方法跑完之后执行（方法级清理）
    void clearUp(){
        System.out.println("=================================================\n");
        this.requestData = null;
        this.deleteUserDTO = null;
        this.enableUserDTO = null;
        this.disableUserDTO = null;
        this.unlockUserDTO = null;
        this.resetPasswordDTP = null;
        this.updateUserDetailDTO = null;
    }

    @AfterAll //整个测试类只跑一次，最后执行（类级释放）
    static void destory(){

    }

    /**
     * 该方法是整个测试程序的通用异常处理方法
     * @param e 要处理的异常
     * @throws JsonProcessingException 如果序列化错误，则抛出该异常
     */
    String exceptionHandler(BusinessException e) throws JsonProcessingException {
        responseData = new ResponseData<>(e.getCode(),e.getMessage(),null);
        return jsonMapper.writeValueAsString(responseData);
    }

    // =================================================== 创建用户 =========================================================

    // =================================================== 创建用户 =========================================================

    // =================================================== 启用用户 =========================================================

    // =================================================== 禁用用户 =========================================================

    // =================================================== 禁用用户 =========================================================

    // =================================================== 重置密码 =========================================================

    // =================================================== 更新用户详情 =========================================================

    // =================================================== 查询用户详情 =========================================================

    // =================================================== 获取用户列表 =========================================================
    @Test
    void demo43() throws JsonProcessingException {
    }
}
