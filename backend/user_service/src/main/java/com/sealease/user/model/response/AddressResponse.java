package com.sealease.user.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AddressResponse{

    private String houseNo;

    private String lane;

    private String landmark;

    private String city;

    private String state;

    private String pinCode;
}
