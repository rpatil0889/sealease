package com.sealease.user.repository;

import com.sealease.user.enums.UserStatus;
import com.sealease.user.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {

    Optional<User> findByEmailOrMobile(String email, String mobile);

    Optional<User> findByEmailAndStatus(String username, UserStatus userStatus);

    Optional<User> findByEmail(String username);

    @Query("""
                SELECT DISTINCT u FROM User u
                WHERE u.username = :value
                   OR u.email = :value
                   OR u.mobile = :value
            """)
    Optional<User> findUserWithAllPermissions(@Param("value") String value);

    Optional<User> findByReferralId(String referralCode);

    Optional<User> findByUsername(String referralCode);
}
