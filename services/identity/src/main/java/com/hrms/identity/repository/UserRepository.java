package com.hrms.identity.repository;

import com.hrms.identity.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmailIgnoreCase(String email);
    List<User> findAllByTenant_Id(UUID tenantId);
    Optional<User> findByIdAndTenant_Id(UUID id, UUID tenantId);
}
