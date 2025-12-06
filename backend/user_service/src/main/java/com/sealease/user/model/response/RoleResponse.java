package com.sealease.user.model.response;

import com.sealease.user.model.entity.CommonFields;
import lombok.*;

import java.util.List;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleResponse extends CommonFields {

    private UUID id;

    private String name;

    private String description;

    private String status;

    private List<ModulePermissionResponse> modulePermission;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ModulePermissionResponse{

        private ModuleResponse module;

        private List<PermissionResponse> permission;

    }
}
