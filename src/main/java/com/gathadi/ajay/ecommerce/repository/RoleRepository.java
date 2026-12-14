package com.gathadi.ajay.ecommerce.repository;

import com.gathadi.ajay.ecommerce.model.AppRole;
import com.gathadi.ajay.ecommerce.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findRoleByRoleName(AppRole roleName);
}
