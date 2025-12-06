package com.sealease.user.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "address")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Address extends CommonFields{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false,length = 50)
    private String houseNo;

    @Column(nullable = false,length = 100)
    private String lane;

    @Column(nullable = false,length = 100)
    private String landmark;

    @Column(nullable = false,length = 50)
    private String city;

    @Column(nullable = false,length = 50)
    private String state;

    @Column(nullable = false,length = 8)
    private String pinCode;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
