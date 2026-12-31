package org.demo.admin.listener;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.config.AccountInit;
import org.demo.admin.dto.OnlineSessionDTO;
import org.demo.admin.entity.GlobalSetting;
import org.demo.admin.exception.BusinessException;
import org.demo.admin.service.SystemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class GlobalInit implements ServletContextListener {
    private static final Logger log = LoggerFactory.getLogger(GlobalInit.class);
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // 数据库连接初始化
        ServletContext sc = sce.getServletContext();
        SqlSessionFactory sqlSessionFactory = AccountInit.getFactory();
        sc.setAttribute("sqlSessionFactory", sqlSessionFactory);
        // Jackson 初始化
        ObjectMapper jsonMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        sce.getServletContext().setAttribute("jsonMapper", jsonMapper);
        jsonMapper.setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL);     // null 不输出
        // 存储在线用户列表的 Map 集合
        Map<String, OnlineSessionDTO> onlineUsers = new HashMap<>();
        sce.getServletContext().setAttribute("onlineUsers", onlineUsers);
        // 全局系统设置
        Map<String,Integer> globalSetting = new HashMap<>();
        String passwordRegex = null;
        SystemService systemService = new SystemService(sqlSessionFactory);
        try{
            GlobalSetting data = systemService.queryGlobalSetting();
            globalSetting.put("expirationDays", data.getExpirationDays());
            globalSetting.put("historyReuseCount", data.getHistoryReuseCount());
            globalSetting.put("maxLoginAttempts", data.getMaxLoginAttempts());
            globalSetting.put("lockoutDurationMin", data.getLockoutDurationMin());
            globalSetting.put("sessionTimeoutMin", data.getSessionTimeoutMin());
            passwordRegex = data.getPasswordRegex();
        }catch (BusinessException e){
            log.error("数据库错误，原因：",e);
        }
        sc.setAttribute("globalSetting",globalSetting);
        sc.setAttribute("passwordRegex",passwordRegex);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ServletContext sc = sce.getServletContext();
        // 移除 AccountDatabase 属性
        sc.removeAttribute("sqlSessionFactory");
        // 移除 jsonMapper 属性
        sc.removeAttribute("jsonMapper");
        // 移除 onlineUsersTable 属性
        sc.removeAttribute("onlineUsersTable");
    }
}
