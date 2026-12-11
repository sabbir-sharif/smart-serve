package com.smartserve.user.service;

import com.smartserve.user.dto.RoleResponse;

import java.util.List;

/**
 * Role query and idempotent baseline seeding operations.
 */
public interface RoleService {

    void seedDefaultRoles();

    List<RoleResponse> getAllRoles();

    RoleResponse getRoleByName(String name);
}
