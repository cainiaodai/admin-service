package org.demo.admin.dto.request.permission;

public class UpdateUserPermissionDTO {
    private Long id;
    private Integer[] permissionIds;

    public UpdateUserPermissionDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer[] getPermissionIds() {
        return permissionIds;
    }

    public void setPermissionIds(Integer[] permissionIds) {
        this.permissionIds = permissionIds;
    }
}
