package com.sealease.user.model.response;

import com.sealease.user.model.entity.CommonFields;
import lombok.*;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PermissionResponse extends CommonFields {

    private UUID id;

    private String code;

    private String status;

    private String description;

}
