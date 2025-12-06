package com.sealease.user.model.entity;

import jakarta.persistence.MappedSuperclass;
import lombok.Data;

import java.time.Instant;

@MappedSuperclass
@Data
public class CommonFields {

    private String createdBy;

    private Instant createdOn;

    private String updatedBy;

    private Instant updatedOn;


}
