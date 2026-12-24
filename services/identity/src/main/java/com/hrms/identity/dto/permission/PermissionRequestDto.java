package com.hrms.identity.dto.permission;

import com.hrms.identity.dto.common.RequestDto;
import com.hrms.identity.model.Permission;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PermissionRequestDto extends RequestDto {
    public interface Create extends RequestDto.Create {}

    private String name;
    private String code;
    private String description;
    private String module;
    private String action;
    private Boolean isActive;

    public Permission toPermission() {
        Permission permission = new Permission();
        permission.setName(name);
        permission.setCode(code);
        permission.setDescription(description);
        permission.setModule(module);
        permission.setAction(action);
        if (isActive != null) permission.setIsActive(isActive);
        return permission;
    }
}
