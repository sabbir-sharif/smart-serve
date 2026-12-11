package com.smartserve.user.mapper;

import com.smartserve.user.dto.RoleResponse;
import com.smartserve.user.entity.Role;
import org.springframework.stereotype.Component;

/**
 * Maps {@link Role} entities to {@link RoleResponse} DTOs.
 */
@Component
public class RoleMapper {

    public RoleResponse toResponse(Role role) {
        return new RoleResponse(role.getId(), role.getName());
    }
}
