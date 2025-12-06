package com.sealease.user.repository;

import com.sealease.user.model.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ModuleRepository extends JpaRepository<Module, UUID> {

    Optional<Module> findByName(String name);

    List<Module> findByNameIn(List<String> moduleNames);
}
