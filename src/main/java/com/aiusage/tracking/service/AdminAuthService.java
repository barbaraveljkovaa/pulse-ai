package com.aiusage.tracking.service;

import com.aiusage.tracking.config.AppProperties;
import com.aiusage.tracking.domain.entity.AdminUserEntity;
import com.aiusage.tracking.dto.request.AdminLoginRequest;
import com.aiusage.tracking.dto.response.AdminLoginResponse;
import com.aiusage.tracking.repository.AdminUserRepository;
import com.aiusage.tracking.security.JwtService;
import java.time.Instant;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminAuthService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AppProperties appProperties;

    public AdminAuthService(
            AdminUserRepository adminUserRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AppProperties appProperties) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.appProperties = appProperties;
    }

    @Transactional(readOnly = true)
    public AdminLoginResponse login(AdminLoginRequest request) {
        AdminUserEntity admin = adminUserRepository
                .findByEmailIgnoreCaseAndActiveIsTrue(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        if (!passwordEncoder.matches(request.password(), admin.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        Instant expiresAt = Instant.now().plus(appProperties.jwt().expiration());
        String token = jwtService.createAdminToken(admin.getId(), admin.getEmail());
        return new AdminLoginResponse(token, "Bearer", expiresAt, admin.getEmail());
    }
}
