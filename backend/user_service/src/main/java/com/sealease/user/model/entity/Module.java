package com.sealease.user.model.entity;

import com.sealease.user.enums.ModuleStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "modules")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Module extends CommonFields{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false,unique = true,length = 20)
    private String name;

    @Column(nullable = false)
    private ModuleStatus status;

    @Column(nullable = false,length = 100)
    private String description;

}
