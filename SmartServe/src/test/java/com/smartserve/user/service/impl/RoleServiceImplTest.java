package com.smartserve.user.service.impl;

import com.smartserve.common.exception.ResourceNotFoundException;
import com.smartserve.user.dto.RoleResponse;
import com.smartserve.user.entity.Role;
import com.smartserve.user.mapper.RoleMapper;
import com.smartserve.user.repository.RoleRepository;
import com.smartserve.user.seed.RoleDataSeeder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

    @Mock
    private RoleRepository roleRepository;

    private RoleServiceImpl roleService;

    @BeforeEach
    void setUp() {
        roleService = new RoleServiceImpl(roleRepository, new RoleMapper());
    }

    @Test
    void seedDefaultRolesCreatesAllFourRequiredRolesWhenEmpty() {
        when(roleRepository.existsByName(any())).thenReturn(false);

        roleService.seedDefaultRoles();

        ArgumentCaptor<Role> captor = ArgumentCaptor.forClass(Role.class);
        verify(roleRepository, times(4)).save(captor.capture());

        assertThat(captor.getAllValues())
                .extracting(Role::getName)
                .containsExactly("CUSTOMER", "ADMIN", "STAFF", "KITCHEN");
        assertThat(captor.getAllValues())
                .extracting(Role::getId)
                .containsOnlyNulls();
    }

    @Test
    void seedDefaultRolesIsIdempotentAndPreservesExistingRoles() {
        when(roleRepository.existsByName("CUSTOMER")).thenReturn(true);
        when(roleRepository.existsByName("ADMIN")).thenReturn(true);
        when(roleRepository.existsByName("STAFF")).thenReturn(false);
        when(roleRepository.existsByName("KITCHEN")).thenReturn(false);

        roleService.seedDefaultRoles();

        ArgumentCaptor<Role> captor = ArgumentCaptor.forClass(Role.class);
        verify(roleRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues())
                .extracting(Role::getName)
                .containsExactly("STAFF", "KITCHEN");

        // Second startup: all four already exist -> zero inserts
        when(roleRepository.existsByName(any())).thenReturn(true);
        roleService.seedDefaultRoles();
        verify(roleRepository, times(2)).save(any());
    }

    @Test
    void getRoleByNameNormalizesAndReturnsRoleOrThrowsNotFound() {
        Role admin = new Role();
        admin.setId(2L);
        admin.setName("ADMIN");
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(admin));
        when(roleRepository.findByName("UNKNOWN")).thenReturn(Optional.empty());

        RoleResponse found = roleService.getRoleByName(" admin ");
        assertThat(found.getId()).isEqualTo(2L);
        assertThat(found.getName()).isEqualTo("ADMIN");

        assertThatThrownBy(() -> roleService.getRoleByName("unknown"))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(roleRepository, never()).save(any());
    }

    @Test
    void getAllRolesMapsEntitiesToDtos() {
        Role customer = new Role();
        customer.setId(1L);
        customer.setName("CUSTOMER");
        when(roleRepository.findAllByOrderByIdAsc()).thenReturn(List.of(customer));

        List<RoleResponse> roles = roleService.getAllRoles();

        assertThat(roles).hasSize(1);
        assertThat(roles.get(0).getName()).isEqualTo("CUSTOMER");
    }

    @Test
    void roleDataSeederInvokesSeedDefaultRoles() {
        RoleDataSeeder seeder = new RoleDataSeeder(roleService);
        when(roleRepository.existsByName(any())).thenReturn(true);

        seeder.run(new DefaultApplicationArguments());

        verify(roleRepository).existsByName("CUSTOMER");
        verify(roleRepository).existsByName("ADMIN");
        verify(roleRepository).existsByName("STAFF");
        verify(roleRepository).existsByName("KITCHEN");
    }
}
