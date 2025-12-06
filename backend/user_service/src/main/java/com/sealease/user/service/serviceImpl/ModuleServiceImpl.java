package com.sealease.user.service.serviceImpl;

import com.sealease.user.enums.ModuleStatus;
import com.sealease.user.enums.PermissionStatus;
import com.sealease.user.model.entity.Module;
import com.sealease.user.model.request.ModuleRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.ModuleResponse;
import com.sealease.user.repository.ModuleRepository;
import com.sealease.user.service.interfaces.ModuleService;
import com.sealease.user.util.ResponseUtility;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ModuleServiceImpl implements ModuleService {

    private final ModuleRepository moduleRepository;
    private final ModelMapper mapper;

    @Override
    public ApiResponse<String> addModule(ModuleRequest request) {

        Optional<Module> optionalModule = moduleRepository.findByName(request.getName().trim().toUpperCase());

        if (optionalModule.isPresent())
            return ResponseUtility.badRequest("Module already exist with name");

        Module module = Module.builder()
                .name(request.getName().trim().toUpperCase())
                .description(request.getDescription())
                .status(ModuleStatus.ACTIVE)
                .build();

        module.setCreatedOn(Instant.now());
        moduleRepository.save(module);

        return ResponseUtility.ok("Module successfully added");
    }

    @Override
    public ApiResponse<String> updateModule(UUID id, ModuleRequest request) {

        Optional<Module> optionalModule = moduleRepository.findById(id);

        if (optionalModule.isEmpty())
            return ResponseUtility.notFound("Module not found");

        Module module = optionalModule.get();
        module.setName(request.getName().trim().toUpperCase());
        module.setDescription(request.getDescription());
        module.setUpdatedOn(Instant.now());
        moduleRepository.save(module);

        return ResponseUtility.ok("Module successfully updated");
    }

    @Override
    public ApiResponse<String> changeModuleStatus(UUID id, String status) {

        if (!PermissionStatus.isValidStatus(status.trim().toUpperCase()))
            return ResponseUtility.badRequest("Module status is not valid");

        Optional<Module> optionalModule = moduleRepository.findById(id);

        if (optionalModule.isEmpty())
            return ResponseUtility.notFound("Module not found");

        Module module = optionalModule.get();
        module.setStatus(ModuleStatus.valueOf(status.trim().toUpperCase()));
        module.setUpdatedOn(Instant.now());
        moduleRepository.save(module);

        return ResponseUtility.ok("Module status successfully updated to " + status);
    }

    @Override
    public ApiResponse<ModuleResponse> getModule(UUID id) {

        Optional<Module> optionalModule = moduleRepository.findById(id);

        if (optionalModule.isEmpty())
            return ResponseUtility.ok("Module successfully fetched", null);

        ModuleResponse moduleResponse = mapper.map(optionalModule, ModuleResponse.class);

        return ResponseUtility.ok("Module successfully fetched", moduleResponse);
    }

    @Override
    public ApiResponse<List<ModuleResponse>> getAllModules() {

        List<Module> moduleList = moduleRepository.findAll();

        List<ModuleResponse> responseList = moduleList.stream()
                .map(module -> mapper.map(module, ModuleResponse.class)).toList();

        return ResponseUtility.ok("All modules fetch successfully", responseList);
    }
}
