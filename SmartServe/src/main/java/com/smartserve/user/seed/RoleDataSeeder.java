package com.smartserve.user.seed;

import com.smartserve.user.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Ensures required system roles exist in MySQL on every application startup.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "smartserve.seed.roles.enabled", havingValue = "true", matchIfMissing = true)
public class RoleDataSeeder implements ApplicationRunner {

    private final RoleService roleService;

    @Override
    public void run(ApplicationArguments args) {
        roleService.seedDefaultRoles();
    }
}
