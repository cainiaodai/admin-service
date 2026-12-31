package org.demo.admin.config;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.IOException;
import java.io.InputStream;

/**
 * Account 数据库连接初始化
 */
public class AccountInit {
    private static SqlSessionFactory factory;
    private static void init (){
        try {
            // 1. 加载配置文件，创建 SqlSessionFactory
            InputStream inputStream = Resources.getResourceAsStream("mybatis-config.xml");
            factory = new SqlSessionFactoryBuilder().build(inputStream);
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    /**
     * 获取 Account 数据库的连接，应用于执行数据库操作。
     * @return
     */
    public static SqlSessionFactory getFactory() {
        if (factory == null){
            init();
            return factory;
        }else
            return factory;
    }
}

