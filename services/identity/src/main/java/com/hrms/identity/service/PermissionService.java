package com.hrms.identity.service;

import com.hrms.identity.dto.common.RequestDto;
import com.hrms.identity.dto.permission.PermissionRequestDto;
import com.hrms.identity.exception.ResourceNotFoundException;
import com.hrms.identity.model.Permission;
import com.hrms.identity.repository.PermissionRepository;
import jakarta.validation.Validator;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PermissionService {
    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private Validator validator;

    public List<Permission> getPermissions() {
        return permissionRepository.findAll();
    }

    public Permission show(UUID id) {
        return findPermission(id);
    }

    public Permission store(PermissionRequestDto request) {
        return permissionRepository.save(request.toPermission());
    }

    public Permission update(UUID id, PermissionRequestDto request) {
        Permission permission = findPermission(id);
        request.setResourceId(id);
        request.validate(validator);
        BeanUtils.copyProperties(request, permission, RequestDto.nullProperties(request));
        return permissionRepository.save(permission);
    }

    public void delete(UUID id) {
        permissionRepository.delete(findPermission(id));
    }

    private Permission findPermission(UUID id) {
        return permissionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Permission not found"));
    }
}
