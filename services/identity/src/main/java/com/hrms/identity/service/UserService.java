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

    public List<User> getUsers() {
        return userRepository.findAll();
    }

    public User show(UUID id) {
        return findUser(id);
    }

    public User store(UserRequestDto request) {
        return userRepository.save(request.toUser(tenantRepository));
    }

    public User update(UUID id, UserRequestDto request) {
        User user = findUser(id);
        request.setResourceId(id);
        request.validate(validator);
        BeanUtils.copyProperties(request, user, RequestDto.nullProperties(request));
        return userRepository.save(user);
    }

    public void delete(UUID id) {
        userRepository.delete(findUser(id));
    }

    private User findUser(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
