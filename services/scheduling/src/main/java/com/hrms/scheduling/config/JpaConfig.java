package com.hrms.scheduling.config;

import com.hrms.scheduling.security.CurrentUser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.UUID;

// Fills created_by, updated_by, created_at and updated_at.
@Configuration
@EnableJpaAuditing
public class JpaConfig {

    @Bean
    AuditorAware<UUID> currentUser() {
        return CurrentUser::id;
    }
}
