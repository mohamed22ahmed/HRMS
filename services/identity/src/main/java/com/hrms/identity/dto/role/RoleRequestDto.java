package com.hrms.identity.dto.role;

import com.hrms.identity.dto.common.RequestDto;
import com.hrms.identity.model.Role;
import com.hrms.identity.repository.TenantRepository;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class RoleRequestDto extends RequestDto {
    public interface Create extends RequestDto.Create {}

    private UUID tenantId;
    private String name;
    private String code;
    private String description;
    private Boolean isActive;

    public Role toRole(TenantRepository tenantRepository) {
        Role role = new Role();
        role.setTenant(tenantId == null ? null : tenantRepository.getReferenceById(tenantId));
        role.setName(name);
        role.setCode(code);
        role.setDescription(description);
        if (isActive != null) role.setIsActive(isActive);
        return role;
    }
}
