package com.sealease.user.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AddressRequest {

    private UUID id;

    private String houseNo;

    private String lane;

    private String landmark;

    private String city;

    private String state;

    private String pinCode;
}
