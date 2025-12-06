package com.sealease.user.service.serviceImpl;

import com.sealease.user.enums.UserStatus;
import com.sealease.user.model.entity.User;
import com.sealease.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository repository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User user = repository.findUserWithAllPermissions(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        List<SimpleGrantedAuthority> authorities =
                user.getRoles().stream()
                        .flatMap(role ->
                                role.getModulePermissions().stream()
                                        .map(mp -> mp.getModule().getName() + "_" + mp.getPermission().getCode())
                        )
                        .map(SimpleGrantedAuthority::new)
                        .toList();

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(authorities)
                .accountExpired(user.getStatus() == UserStatus.DELETED)
                .accountLocked(user.getStatus() == UserStatus.SUSPENDED)
                .credentialsExpired(false)
                .disabled(user.getStatus() == UserStatus.INACTIVE)
                .build();
    }
}
