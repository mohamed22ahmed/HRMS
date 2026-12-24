package com.hrms.identity.service;

import com.hrms.identity.dto.common.RequestDto;
import com.hrms.identity.dto.role.RoleRequestDto;
import com.hrms.identity.exception.ResourceNotFoundException;
import com.hrms.identity.model.Role;
import com.hrms.identity.repository.RoleRepository;
import com.hrms.identity.repository.TenantRepository;
import jakarta.validation.Validator;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RoleService {
    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private Validator validator;

    public List<Role> getRoles() {
        return roleRepository.findAll();
    }

    public Role show(UUID id) {
        return findRole(id);
    }

    public Role store(RoleRequestDto request) {
        return roleRepository.save(request.toRole(tenantRepository));
    }

    public Role update(UUID id, RoleRequestDto request) {
        Role role = findRole(id);
        request.setResourceId(id);
        request.validate(validator);
        BeanUtils.copyProperties(request, role, RequestDto.nullProperties(request));
        if (request.getTenantId() != null) {
            role.setTenant(tenantRepository.getReferenceById(request.getTenantId()));
        }
        return roleRepository.save(role);
    }

    public void delete(UUID id) {
        roleRepository.delete(findRole(id));
    }

    private Role findRole(UUID id) {
        return roleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
    }
}
