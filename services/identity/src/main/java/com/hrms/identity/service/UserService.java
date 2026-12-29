package com.hrms.identity.service;

import com.hrms.identity.dto.common.RequestDto;
import com.hrms.identity.dto.tenant.TenantRequestDto;
import com.hrms.identity.dto.user.UserRequestDto;
import com.hrms.identity.exception.ResourceNotFoundException;
import com.hrms.identity.model.Tenant;
import com.hrms.identity.model.User;
import com.hrms.identity.repository.TenantRepository;
import com.hrms.identity.repository.UserRepository;
import jakarta.validation.Validator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {
    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private Validator validator;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<User> getUsers() {
        UUID tenantId = currentTenantId();
        return tenantId == null ? userRepository.findAll() : userRepository.findAllByTenant_Id(tenantId);
    }

    public User show(UUID id) {
        return findUser(id);
    }

    public User store(UserRequestDto request) {
        User user = request.toUser(tenantRepository);
        boolean saasAdmin = isSaasAdmin();
        if (!saasAdmin) {
            if ("SAAS_ADMIN".equalsIgnoreCase(user.getUserType())) throw new org.springframework.security.access.AccessDeniedException("Cannot create SaaS administrators");
            UUID tenantId = currentTenantId();
            user.setTenant(tenantRepository.getReferenceById(tenantId));
        }
        if (user.getPassword() != null && !user.getPassword().isBlank()) user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public User update(UUID id, UserRequestDto request) {
        User user = findUser(id);
        request.setResourceId(id);
        request.validate(validator);
        BeanUtils.copyProperties(request, user, RequestDto.nullProperties(request));
        if (!isSaasAdmin() && "SAAS_ADMIN".equalsIgnoreCase(user.getUserType())) throw new org.springframework.security.access.AccessDeniedException("Cannot assign SaaS administrator role");
        if (request.getPassword() != null && !request.getPassword().isBlank()) user.setPassword(passwordEncoder.encode(request.getPassword()));
        return userRepository.save(user);
    }

    public void delete(UUID id) {
        userRepository.delete(findUser(id));
    }

    private User findUser(UUID id) {
        UUID tenantId = currentTenantId();
        return (tenantId == null ? userRepository.findById(id) : userRepository.findByIdAndTenant_Id(id, tenantId))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private UUID currentTenantId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwt) || isSaasAdmin()) return null;
        Object value = jwt.getToken().getClaim("tenant_id");
        if (value == null) throw new org.springframework.security.access.AccessDeniedException("Tenant context is required");
        return UUID.fromString(value.toString());
    }

    private boolean isSaasAdmin() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_SAAS_ADMIN"));
    }
}
