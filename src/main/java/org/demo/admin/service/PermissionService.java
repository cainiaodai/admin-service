package org.demo.admin.service;

import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.common.PermissionTreeNode;
import org.demo.admin.common.PermissionTreeUtils;
import org.demo.admin.entity.Permissions;
import org.demo.admin.mapper.PermissionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class PermissionService {
    private final SqlSessionFactory sqlSessionFactory;
    private static final Logger log = LoggerFactory.getLogger(PermissionService.class);

    public PermissionService(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    /**
     * 该方法用于查询权限列表
     * @return 返回一个包含权限列表的 List&lt;PermissionTreeNode&gt; 实例
     *
     */
    public List<PermissionTreeNode> queryPermissionList(){
        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            PermissionMapper permissionMapper = sqlSession.getMapper(PermissionMapper.class);
            List<Permissions> all = permissionMapper.queryPermissionsList(); // MyBatis 查全表
            return PermissionTreeUtils.buildPermissionTree(all);
        }catch (PersistenceException e){
            log.error("数据库错误， 原因: ",e);
            throw e;
        }
    }

}
