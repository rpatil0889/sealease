package com.sealease.user.model.response;

import com.sealease.user.enums.UserStatus;
import com.sealease.user.model.entity.CommonFields;
import lombok.*;

import java.util.List;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponse extends CommonFields {

    private UUID id;

    private String username;

    private String firstName;

    private String middleName;

    private String lastName;

    private String email;

    private String mobile;

    private UserStatus status;

    private List<AddressResponse> addresses;

    private List<String> roles;
}
