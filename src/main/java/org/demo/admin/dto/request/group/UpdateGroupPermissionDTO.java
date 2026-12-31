package org.demo.admin.dto.request.group;

public class UpdateGroupPermissionDTO {
    private Long id;
    private Integer[] permissionIds;

    public UpdateGroupPermissionDTO() {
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
