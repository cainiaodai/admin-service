package org.demo.admin.mapper;

import org.apache.ibatis.annotations.Param;
import org.demo.admin.entity.Depts;

public interface DeptsMapper {
    /**
     * 创建部门
     *
     * @param dept 待创建的部门
     */
    void create(Depts dept);

    /**
     * 通过 deptId 查询部门信息
     * @param deptId 待查询的 deptId
     * @return 查询成功返回该部门的信息，查询失败则返回 null
     */
    Depts queryDeptByDeptId(Long deptId);

    /**
     * 通过deptId 查询 deptName
     */
    String queryDeptNameByDeptId(Long deptId);

    /**
     * 通过 parentId 与 deptName 查询指定部门的 id
     * @param parentId 父部门id
     * @param deptName 部门名称
     */
    Long queryDeptidByParentIdAndDeptName(@Param("parentId") Long parentId, @Param("deptName") String deptName);

    /**
     * 通过 parentId 查询指定部门下，下一个同层级排序序号。
     * @param parentId 要查询的父亲部门ID
     * @return 返回统计后的数量
     */
    Long queryNextSortOrder(Long parentId);

    /**
     * 更新部门 path
     *
     * @param deptId  要更新 deptId
     * @param newPath 要更新的 path
     */
    void updatePathByDeptId(@Param("deptId") Long deptId, @Param("newPath") String newPath);

    /**
     * 删除部门
     * @param deptId 要删除的部门 id
     */
    void delete(Long deptId);

    /**
     * 通过 deptId 更新 name 和 description
     * @param deptId 要更新的 部门id
     * @param newName 新名称
     * @param newDesc 新描述
     */
    void updateNameAndDescriptionByDeptId(@Param("deptId") Long deptId,@Param("newName") String newName,@Param("newDesc") String newDesc);

    /**
     * 通过 deptId 判断指定部门是否存在
     * @param deptId 部门id
     * @return true 存在，false 不存在
     */
    boolean existByDeptId(Long deptId);

    /**
     * 通过 userId 查询该用户所在的部门名称
     */
    String queryDeptNameByUserId(Long userId);

    /**
     * 通过 deptId 判断指定部门是否还有子部门
     * @param deptId 部门 id
     * @return true=有子部门，false=没有
     */
    boolean hasChildren(@Param("deptId") Long deptId);

    /**
     * 判断部门是否还有成员
     * @param deptId 部门 id
     * @return true=有成员，false=没有
     */
    Boolean hasMembers(@Param("deptId") Long deptId);

    /**
     * 判断指定部门的同层级是否有和新部门名称相同的部门
     * @param deptId id
     * @param newDeptName 新部门名称
     */
    Boolean hasSiblingDeptWithName(@Param("deptId") Long deptId, @Param("newDeptName") String newDeptName);
}
