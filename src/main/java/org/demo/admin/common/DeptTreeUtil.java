package org.demo.admin.common;


import org.demo.admin.dto.response.DeptListDTO;
import org.demo.admin.entity.Depts;

import java.util.*;

/**
 * 部门树转换工具类。
 */
public final class DeptTreeUtil {

    private DeptTreeUtil() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * 将数据库查询出的 Depts 列表转换为部门树。
     *
     * @param deptList 数据库查询出的全部部门
     * @return 只包含根节点的树节点列表，子节点保存在 children 中
     */
    public static List<DeptListDTO> buildTree(List<DeptListDTO> deptList) {
        List<DeptListDTO> rootList = new ArrayList<>();

        if (deptList == null || deptList.isEmpty()) {
            return rootList;
        }

        // 保存转换后的全部树节点
        List<DeptListDTO> nodeList = new ArrayList<>();

        // 通过部门 id 快速找到对应的树节点
        Map<Long, DeptListDTO> nodeMap = new HashMap<>();

        // 第一遍：将数据库实体转换为树节点
        for (DeptListDTO dept : deptList) {
            DeptListDTO node = new DeptListDTO(dept);

            nodeList.add(node);
            nodeMap.put(node.getId(), node);
        }

        // 第二遍：组装父子关系
        for (DeptListDTO node : nodeList) {
            Long parentId = node.getParentId();

            // parentId 为 null，说明当前节点是根节点
            if (parentId == null) {
                rootList.add(node);
                continue;
            }

            DeptListDTO parent = nodeMap.get(parentId);

            if (parent != null) {
                parent.getChildren().add(node);
            } else {
                // 父节点不存在，暂时作为根节点返回，避免数据丢失
                rootList.add(node);
            }
        }

        // 对根节点和每一级子节点进行排序
        sortTree(rootList);

        return rootList;
    }

    /**
     * 按照 sortOrder 排序，sortOrder 相同时按照 id 排序。
     */
    private static void sortTree(List<DeptListDTO> nodeList) {
        nodeList.sort(
                Comparator.comparingLong(DeptListDTO::getSortOrder)
                        .thenComparing(DeptListDTO::getId)
        );

        for (DeptListDTO node : nodeList) {
            List<DeptListDTO> children = node.getChildren();

            if (children != null && !children.isEmpty()) {
                sortTree(children);
            }
        }
    }
}