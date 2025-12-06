package com.sealease.user.model.entity;

import com.sealease.user.enums.RoleStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "roles")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Role extends CommonFields{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false,unique = true,length = 50)
    private String name;

    @Column(nullable = false)
    private RoleStatus status;

    @Column(nullable = false,length = 100)
    private String description;

    @Builder.Default
    @OneToMany(
            mappedBy = "role",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER
    )
    private List<RoleModulePermission> modulePermissions = new ArrayList<>();


}
