package com.hrms.identity.dto.user;

import com.hrms.identity.dto.common.RequestDto;
import com.hrms.identity.model.User;
import com.hrms.identity.repository.TenantRepository;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;


@Getter
@Setter
public class UserRequestDto extends RequestDto {
    public interface Create extends RequestDto.Create {}

    private UUID tenantId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String password;
    private String avatar;
    private String userType;
    private String status;
    private Boolean isVerified;
    private Instant verifiedAt;
    private Instant lastLoginAt;
    private Instant passwordChangedAt;


    public User toUser(TenantRepository tenantRepository) {
        User user = new User();
        user.setTenant(tenantId == null ? null : tenantRepository.getReferenceById(tenantId));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(password);
        user.setAvatar(avatar);
        user.setUserType(userType);
        user.setStatus(status);
        user.setIsVerified(isVerified);
        user.setVerifiedAt(verifiedAt);
        user.setLastLoginAt(lastLoginAt);
        user.setPasswordChangedAt(passwordChangedAt);
        return user;
    }
}
