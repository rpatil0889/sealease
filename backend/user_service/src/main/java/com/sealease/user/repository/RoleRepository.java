package com.sealease.user.repository;

import com.sealease.user.enums.RoleStatus;
import com.sealease.user.model.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {

    Optional<Role> findByName(String name);

    List<Role> findByNameInAndStatus(List<String> roles, RoleStatus roleStatus);
}
