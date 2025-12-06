package com.sealease.user.service.serviceImpl;

import com.sealease.user.enums.RoleStatus;
import com.sealease.user.enums.UserStatus;
import com.sealease.user.model.entity.Address;
import com.sealease.user.model.entity.Role;
import com.sealease.user.model.entity.User;
import com.sealease.user.model.request.UserRequest;
import com.sealease.user.model.response.AddressResponse;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.UserResponse;
import com.sealease.user.repository.RoleRepository;
import com.sealease.user.repository.UserRepository;
import com.sealease.user.repository.specifications.UserSpecification;
import com.sealease.user.service.interfaces.UserService;
import com.sealease.user.util.ResponseUtility;
import com.sealease.user.util.SequenceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.sealease.user.constant.ApplicationConstant.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final SequenceUtils sequenceUtils;
    private final ModelMapper mapper;

    @Override
    @Transactional
    public ApiResponse<String> addUser(UserRequest request) {

        log.info("addUser API request: {}", request);

        // 1. Check if user exists by email or mobile
        if (userRepository.findByEmailOrMobile(request.getEmail(), request.getMobile()).isPresent()) {
            return ResponseUtility.badRequest("User already exists with given email or mobile");
        }

        // 2. Build user object
        User.UserBuilder userBuilder = User.builder()
                .firstName(request.getFirstName())
                .middleName(request.getMiddleName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .status(UserStatus.ACTIVE)
                .username(sequenceUtils.getNextSequenceNumber(USER_SEQUENCE, EXT_USER_PREFIX, USER_SEQUENCE_LENGTH));

        // 3. Map addresses and set owning side
        if (request.getAddresses() != null && !request.getAddresses().isEmpty()) {
            List<Address> addressList = request.getAddresses().stream()
                    .map(a -> mapper.map(a, Address.class))
                    .toList();

            // Set the owning side
            addressList.forEach(address -> address.setUser(userBuilder.build()));
            userBuilder.addresses(addressList);
        }

        // 4. Map roles
        List<String> roleNames = request.getRoles().stream()
                .map(String::trim)
                .map(String::toUpperCase)
                .distinct()
                .toList();
        List<Role> roles = roleRepository.findByNameInAndStatus(roleNames, RoleStatus.ACTIVE);
        userBuilder.roles(roles);

        // 5. Build user entity
        User user = userBuilder.build();
        user.setCreatedOn(Instant.now());

        // 6. Ensure addresses point to saved user (after user ID is generated)
        if (user.getAddresses() != null) {
            user.getAddresses().forEach(address -> {
                address.setCreatedOn(Instant.now());
                address.setUser(user);
            });
        }
        userRepository.save(user);

        return ResponseUtility.ok("User successfully added");
    }

    @Override
    @Transactional
    public ApiResponse<String> updateUser(UUID id, UserRequest request) {

        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) {
            return ResponseUtility.notFound("User not found");
        }

        User user = optionalUser.get();

        if (request.getFirstName() != null)
            user.setFirstName(request.getFirstName());
        if (request.getMiddleName() != null)
            user.setMiddleName(request.getMiddleName());
        if (request.getLastName() != null)
            user.setLastName(request.getLastName());
        if (request.getEmail() != null)
            user.setEmail(request.getEmail());
        if (request.getMobile() != null)
            user.setMobile(request.getMobile());

        if (request.getRoles() != null) {
            // Normalize requested role names
            List<String> requestedRoleNames = request.getRoles().stream()
                    .map(String::trim)
                    .map(String::toUpperCase)
                    .distinct()
                    .toList();

            // Fetch all roles from DB that match requested names and are ACTIVE
            List<Role> requestedRoles = roleRepository.findByNameInAndStatus(requestedRoleNames, RoleStatus.ACTIVE);

            // Current roles of user
            List<Role> currentRoles = user.getRoles();

            // Roles to remove: exist in currentRoles but not in requestedRoles
            currentRoles.removeIf(role -> requestedRoles.stream().noneMatch(r -> r.getName().equals(role.getName())));

            // Roles to add: exist in requestedRoles but not in currentRoles
            requestedRoles.forEach(role -> {
                boolean exists = currentRoles.stream().anyMatch(r -> r.getName().equals(role.getName()));
                if (!exists) {
                    currentRoles.add(role);
                }
            });

            user.setRoles(currentRoles);
        }

        if (request.getAddresses() != null) {

            List<Address> toRemove = user.getAddresses().stream()
                    .filter(addr -> request.getAddresses().stream()
                            .noneMatch(req -> req.getId() != null && req.getId().equals(addr.getId())))
                    .toList();
            toRemove.forEach(addr -> user.getAddresses().remove(addr));

            List<Address> updatedAddresses = request.getAddresses().stream()
                    .map(addrReq -> {
                        Address address;
                        if (addrReq.getId() != null) {
                            address = user.getAddresses().stream()
                                    .filter(a -> a.getId().equals(addrReq.getId()))
                                    .findFirst()
                                    .orElse(mapper.map(addrReq, Address.class));
                            address.setCreatedOn(Instant.now());
                        } else {
                            address = mapper.map(addrReq, Address.class);
                            address.setUpdatedOn(Instant.now());
                        }
                        address.setUser(user);
                        return address;
                    }).toList();

            user.getAddresses().clear();
            user.getAddresses().addAll(updatedAddresses);
        }

        user.setUpdatedOn(Instant.now());
        userRepository.save(user);

        return ResponseUtility.ok("User successfully updated");
    }

    @Override
    public ApiResponse<String> changeUserStatus(UUID id, String status) {

        if (!UserStatus.isValidStatus(status.trim().toUpperCase()))
            return ResponseUtility.badRequest("Invalid user status");

        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty())
            return ResponseUtility.notFound("User not found");

        User user = optionalUser.get();
        user.setStatus(UserStatus.valueOf(status.trim().toUpperCase()));
        user.setUpdatedOn(Instant.now());
        userRepository.save(user);

        return ResponseUtility.ok("User status successfully changed");
    }

    @Override
    public ApiResponse<UserResponse> getUser(UUID id) {

        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) {
            return ResponseUtility.ok("User successfully fetched", null);
        }

        User user = optionalUser.get();
        log.info("User details: {}", user);
        List<String> roleList = optionalUser.get().getRoles().stream()
                .map(Role::getName)
                .toList();
        List<AddressResponse> addressList = user.getAddresses().stream()
                .map(address -> mapper.map(address, AddressResponse.class)).toList();

        UserResponse response = UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .firstName(user.getFirstName())
                .middleName(user.getMiddleName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .mobile(user.getMobile())
                .status(user.getStatus())
                .roles(roleList)
                .addresses(addressList)
                .build();

        return ResponseUtility.ok("User status successfully changed", response);
    }

    @Override
    public ApiResponse<List<UserResponse>> getAllUsers() {

        List<User> userList = userRepository.findAll();

        List<UserResponse> response = userList.stream().map(user -> {
            UserResponse userResponse = new UserResponse();
            userResponse.setId(user.getId());
            userResponse.setUsername(user.getUsername());
            userResponse.setFirstName(user.getFirstName());
            userResponse.setMiddleName(user.getMiddleName());
            userResponse.setLastName(user.getLastName());
            userResponse.setEmail(user.getEmail());
            userResponse.setMobile(user.getMobile());
            userResponse.setStatus(user.getStatus());
            userResponse.setCreatedOn(user.getCreatedOn());
            userResponse.setCreatedBy(user.getCreatedBy());
            userResponse.setUpdatedOn(user.getUpdatedOn());
            userResponse.setUpdatedBy(user.getUpdatedBy());

            List<String> roleList = user.getRoles().stream()
                    .map(Role::getName)
                    .toList();
            userResponse.setRoles(roleList);

            if (user.getAddresses() != null) {
                List<AddressResponse> addresses = user.getAddresses().stream()
                        .map(address -> mapper.map(address, AddressResponse.class))
                        .toList();
                userResponse.setAddresses(addresses);
            } else {
                userResponse.setAddresses(List.of());
            }

            return userResponse;
        }).toList();

        return ResponseUtility.ok("User list fetched successfully", response);
    }

    @Override
    public ApiResponse<Page<UserResponse>> getUsersPaginated(int page, int size, String keyword) {

        Pageable pageable = PageRequest.of(page, size);

        Specification<User> spec = UserSpecification.withKeyword(keyword);

        Page<User> usersPage = userRepository.findAll(spec, pageable);

        Page<UserResponse> responsePage = usersPage.map(user -> {
            UserResponse userResponse = new UserResponse();
            userResponse.setId(user.getId());
            userResponse.setUsername(user.getUsername());
            userResponse.setFirstName(user.getFirstName());
            userResponse.setMiddleName(user.getMiddleName());
            userResponse.setLastName(user.getLastName());
            userResponse.setEmail(user.getEmail());
            userResponse.setMobile(user.getMobile());
            userResponse.setStatus(user.getStatus());
            return userResponse;
        });

        return ResponseUtility.ok("Users fetched successfully", responsePage);
    }
}
