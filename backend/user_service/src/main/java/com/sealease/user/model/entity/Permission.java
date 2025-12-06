package com.sealease.user.model.entity;

import com.sealease.user.enums.PermissionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "permissions")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Permission extends CommonFields{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false,unique = true,length = 20)
    private String code;

    @Column(nullable = false)
    private PermissionStatus status;

    @Column(nullable = false,length = 100)
    private String description;
}
