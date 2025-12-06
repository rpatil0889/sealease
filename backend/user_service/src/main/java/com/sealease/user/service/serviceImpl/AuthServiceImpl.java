package com.sealease.user.service.serviceImpl;

import com.sealease.user.constant.ApplicationConstant;
import com.sealease.user.enums.RoleStatus;
import com.sealease.user.enums.UserStatus;
import com.sealease.user.model.entity.Role;
import com.sealease.user.model.entity.User;
import com.sealease.user.model.request.AuthRequest;
import com.sealease.user.model.request.RegisterUserRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.AuthResponse;
import com.sealease.user.repository.RoleRepository;
import com.sealease.user.repository.UserRepository;
import com.sealease.user.service.interfaces.AuthService;
import com.sealease.user.util.JwtUtil;
import com.sealease.user.util.ResponseUtility;
import com.sealease.user.util.SequenceUtils;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authManager;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final SequenceUtils sequenceUtils;

    @Transactional
    public ApiResponse<String> registerUser(RegisterUserRequest request) {

        Optional<User> optionalUser = userRepository.findByEmailOrMobile(request.getEmail(),
                request.getMobile());

        if (optionalUser.isPresent())
            return ResponseUtility.badRequest("User is already exist with either email or mobile");
        User referrerUser = null;
        if (!StringUtils.isEmpty(request.getReferralCode())) {
            Optional<User> referrer=userRepository.findByUsername(request.getReferralCode());
            if (referrer.isEmpty()){
                return ResponseUtility.badRequest("Invalid referral code");
            }
            else {
                referrerUser=referrer.get();
            }
        }
        String username = sequenceUtils.getNextSequenceNumber(ApplicationConstant.USER_SEQUENCE,
                ApplicationConstant.EXT_USER_PREFIX, ApplicationConstant.USER_SEQUENCE_LENGTH);
        List<Role> roles = roleRepository.findByNameInAndStatus(List.of("USER"), RoleStatus.ACTIVE);
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .username(username)
                .password(passwordEncoder.encode(request.getPassword()))
                .status(UserStatus.ACTIVE)
                .referralId(referrerUser!=null ? referrerUser.getUsername() : null)
                .roles(roles).build();

        user.setCreatedOn(Instant.now());
        userRepository.save(user);

        return ResponseUtility.ok("User successfully registered");

    }

    @Transactional
    public ApiResponse<AuthResponse> login(AuthRequest request) {

        try {

            authManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(),
                    request.getPassword()));

            String username = request.getUsername();
            Optional<User> optionalUser = userRepository.findUserWithAllPermissions(username);

            if (optionalUser.isEmpty())
                return ResponseUtility.badRequest("User not found");

            User user = optionalUser.get();
            Instant now = Instant.now();

            // Generate JWT access token
            String accessToken = jwtUtil.generateAccessToken(user, now);
            String refreshTokenToken = jwtUtil.generateRefreshToken(user, now);
            AuthResponse response = AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshTokenToken)
                    .build();

            return ResponseUtility.ok("Login successful", response);

        } catch (AuthenticationException e) {
            return ResponseUtility.internalServerError("Bad Credentials", e.getMessage());
        }
    }

    @Override
    public ApiResponse<AuthResponse> refreshToken(String refreshToken) {

        try {
            if (!jwtUtil.validateToken(refreshToken)) {
                return ResponseUtility.badRequest("Invalid refresh token");
            }

            String username = jwtUtil.extractUsername(refreshToken);
            Optional<User> optionalUser = userRepository.findUserWithAllPermissions(username);

            if (optionalUser.isEmpty())
                return ResponseUtility.badRequest("User not found");

            User user = optionalUser.get();
            Instant now = Instant.now();

            // Generate new JWT access token
            String newAccessToken = jwtUtil.generateAccessToken(user, now);
            String newRefreshToken = jwtUtil.generateRefreshToken(user, now);
            AuthResponse response = AuthResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .build();

            return ResponseUtility.ok("Token refreshed successfully", response);

        } catch (Exception e) {
            log.error("Error refreshing token: {}", e.getMessage());
            return ResponseUtility.internalServerError("Error refreshing token", e.getMessage());
        }

    }

}
