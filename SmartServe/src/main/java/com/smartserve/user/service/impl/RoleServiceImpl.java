package com.smartserve.user.service.impl;

import com.smartserve.common.exception.ResourceNotFoundException;
import com.smartserve.user.dto.RoleResponse;
import com.smartserve.user.entity.Role;
import com.smartserve.user.mapper.RoleMapper;
import com.smartserve.user.repository.RoleRepository;
import com.smartserve.user.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Service implementation for idempotent role seeding and role lookup.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    public static final List<String> DEFAULT_ROLES = List.of("CUSTOMER", "ADMIN", "STAFF", "KITCHEN");

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    @Override
    @Transactional
    public void seedDefaultRoles() {
        for (String roleName : DEFAULT_ROLES) {
            if (!roleRepository.existsByName(roleName)) {
                Role role = new Role();
                role.setName(roleName);
                roleRepository.save(role);
                log.info("Seeded missing default role: {}", roleName);
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> getAllRoles() {
        return roleRepository.findAllByOrderByIdAsc()
                .stream()
                .map(roleMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse getRoleByName(String name) {
        String normalized = name != null ? name.trim().toUpperCase(Locale.ROOT) : "";
        Role role = roleRepository.findByName(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with name: " + normalized));
        return roleMapper.toResponse(role);
    }
}
