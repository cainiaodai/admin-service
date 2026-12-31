package org.demo.admin.common;

import org.demo.admin.entity.Permissions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class PermissionTreeUtils {

    private PermissionTreeUtils() {
    }

    /**
     * 将平面的权限列表组装成树结构
     *
     * @param permissions 权限表全量数据（平铺列表）
     * @return 根节点列表（一级菜单），每个节点的 children 已按 sortOrder 升序排序
     */
    public static List<PermissionTreeNode> buildPermissionTree(List<Permissions> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return Collections.emptyList();
        }

        // 1. 转为树节点，并用 id 建索引，后续挂载 O(1) 查找
        Map<Long, PermissionTreeNode> nodeMap = new HashMap<>();
        for (Permissions p : permissions) {
            nodeMap.put(p.getId(), toNode(p));
        }

        // 2. 挂载：parentId 为 null 或父节点不在本次数据中的，视为根节点
        List<PermissionTreeNode> roots = new ArrayList<>();
        for (Permissions p : permissions) {
            PermissionTreeNode node = nodeMap.get(p.getId());
            if (p.getParentId() == null || !nodeMap.containsKey(p.getParentId())) {
                roots.add(node);
            } else {
                nodeMap.get(p.getParentId()).addChild(node);
            }
        }

        // 3. 逐层按 sortOrder 排序
        sortTree(roots);
        return roots;
    }

    private static PermissionTreeNode toNode(Permissions p) {
        PermissionTreeNode node = new PermissionTreeNode();
        node.setId(p.getId());
        node.setName(p.getName());
        node.setDescription(p.getDescription());
        node.setCode(p.getCode());
        node.setType(p.getType());
        node.setParentId(p.getParentId());
        node.setLevel(p.getLevel());
        node.setSortOrder(p.getSortOrder());
        return node;
    }

    private static void sortTree(List<PermissionTreeNode> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return;
        }
        nodes.sort(Comparator.comparingLong(n -> n.getSortOrder() == null ? 0L : n.getSortOrder()));
        for (PermissionTreeNode node : nodes) {
            sortTree(node.getChildren());
        }
    }
}