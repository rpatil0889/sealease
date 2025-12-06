package com.sealease.user.util;

import com.sealease.user.model.entity.Role;
import com.sealease.user.model.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
public class JwtUtil {

    @Value("${jwt.private-key}")
    private String privateKeyPath;

    @Value("${jwt.public-key}")
    private String publicKeyPath;

    @Value("${jwt.access-token-exp}")
    private String accessTokenExp;

    @Value("${jwt.refresh-token-exp}")
    private String refreshTokenExp;

    private PrivateKey privateKey;

    private PublicKey publicKey;

    @PostConstruct
    public void init() {
        try {
            // Remove PEM headers/footers if present
            privateKeyPath = privateKeyPath
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] privBytes = Base64.getDecoder().decode(privateKeyPath);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privBytes);
            privateKey = KeyFactory.getInstance("RSA").generatePrivate(keySpec);

            publicKeyPath = publicKeyPath
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] pubBytes = Base64.getDecoder().decode(publicKeyPath);
            X509EncodedKeySpec pubKeySpec = new X509EncodedKeySpec(pubBytes);
            publicKey = KeyFactory.getInstance("RSA").generatePublic(pubKeySpec);

            log.info("JWT keys initialized successfully.");
        } catch (Exception e) {
            log.error("Error initializing JWT keys", e);
            throw new RuntimeException("Failed to initialize JWT keys", e);
        }
    }

    public String generateAccessToken(User user, Instant now) {

        List<String> authorities =
                user.getRoles().stream()
                        .flatMap(role ->
                                role.getModulePermissions().stream()
                                        .map(mp -> mp.getModule().getName() + "_" + mp.getPermission().getCode())
                        )
                        .toList();

        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("roles", user.getRoles().stream().map(Role::getName).toList())
                .claim("authorities", authorities)
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(Long.parseLong(accessTokenExp))))
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }

    public String generateRefreshToken(User user, Instant now) {

        return Jwts.builder()
                .setSubject(user.getUsername())
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(Long.parseLong(refreshTokenExp))))
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(publicKey)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException ex) {
            return false;
        }
    }

    public String extractUsername(String token) {
        return Jwts.parserBuilder().setSigningKey(publicKey).build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

}
