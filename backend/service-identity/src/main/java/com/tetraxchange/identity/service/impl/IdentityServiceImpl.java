package com.tetraxchange.identity.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tetraxchange.common.Identity;
import com.tetraxchange.identity.dto.request.LoginRequest;
import com.tetraxchange.identity.dto.request.RegisterRequest;
import com.tetraxchange.identity.dto.response.IdentityResponse;
import com.tetraxchange.identity.mapper.IdentityMapper;
import com.tetraxchange.identity.service.IIdentityService;
import com.tetraxchange.identity.dto.request.ChangeUsernameRequest;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class IdentityServiceImpl
        extends ServiceImpl<IdentityMapper, Identity>
        implements IIdentityService {

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_]{3,50}$");

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                    "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
            );

    @Resource
    private JwtEncoder jwtEncoder;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.audience}")
    private String audience;

    @Value("${jwt.expiration}")
    private long expiration;

    // ========================================
    // Register Identity
    // ========================================

    @Override
    @Transactional
    public IdentityResponse register(RegisterRequest request) {

        validateRegisterRequest(request);

        String username = request.getUsername().trim();

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String role = request.getRole() == null
                ? "BUYER"
                : request.getRole()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!role.equals("BUYER") && !role.equals("SELLER")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Registration role must be BUYER or SELLER"
            );
        }

        Identity identity = new Identity();

        identity.setUsername(username);
        identity.setEmail(email);
        identity.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        identity.setRole(role);
        identity.setIsActive(true);
        identity.setCreatedAt(LocalDateTime.now());

        try {

            if (!save(identity)) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Failed to register identity"
                );
            }

        } catch (DuplicateKeyException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username or email already exists"
            );
        }

        return toIdentityResponse(identity);
    }

    // ========================================
    // Login
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public IdentityResponse login(LoginRequest request) {

        validateLoginRequest(request);

        String identifier =
                request.getUsernameOrEmail().trim();

        Identity identity;

        if (identifier.contains("@")) {

            identity = lambdaQuery()
                    .eq(
                            Identity::getEmail,
                            identifier.toLowerCase(Locale.ROOT)
                    )
                    .one();

        } else {

            identity = lambdaQuery()
                    .eq(Identity::getUsername, identifier)
                    .one();
        }

        if (identity == null ||
                !passwordEncoder.matches(
                        request.getPassword(),
                        identity.getPassword()
                )) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username/email or password"
            );
        }

        if (!Boolean.TRUE.equals(identity.getIsActive())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is disabled"
            );
        }

        IdentityResponse response =
                toIdentityResponse(identity);

        response.setAccessToken(generateToken(identity));
        response.setTokenType("Bearer");
        response.setExpiresIn(expiration);

        return response;
    }

    // ========================================
    // Find Identity
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public IdentityResponse findById(Integer id) {

        if (id == null || id <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid identity ID"
            );
        }

        Identity identity = baseMapper.selectById(id);

        if (identity == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Identity not found"
            );
        }

        if (!Boolean.TRUE.equals(identity.getIsActive())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is disabled"
            );
        }

        return toIdentityResponse(identity);
    }

    // ========================================
    // Generate RSA JWT
    // ========================================

    @Override
    @Transactional
    public void changePassword(Integer id, String currentPassword, String newPassword) {
        if (currentPassword == null || currentPassword.isBlank() || currentPassword.getBytes(StandardCharsets.UTF_8).length > 72
                || newPassword == null || newPassword.isBlank() || newPassword.length() < 8
                || newPassword.getBytes(StandardCharsets.UTF_8).length > 72 || newPassword.equals(currentPassword)) {
            throw badRequest("Choose a different password with at least 8 characters and at most 72 UTF-8 bytes");
        }
        Identity identity = baseMapper.selectById(id);
        if (identity == null || !Boolean.TRUE.equals(identity.getIsActive())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account unavailable");
        }
        if (!passwordEncoder.matches(currentPassword, identity.getPassword())) {
            throw badRequest("Current password is incorrect");
        }
        boolean updated = lambdaUpdate().eq(Identity::getId, id)
                .eq(Identity::getPassword, identity.getPassword())
                .set(Identity::getPassword, passwordEncoder.encode(newPassword)).update();
        if (!updated) throw new ResponseStatusException(HttpStatus.CONFLICT, "Password changed concurrently; try again");
    }


// ========================================
// CHANGE USERNAME
// ========================================

    @Override
    @Transactional
    public IdentityResponse changeUsername(
            Integer id,
            ChangeUsernameRequest request
    ) {

        // ========================================
        // VALIDATE AUTHENTICATED IDENTITY
        // ========================================

        if (id == null || id <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated identity"
            );
        }

        // ========================================
        // VALIDATE REQUEST
        // ========================================

        if (request == null) {

            throw badRequest(
                    "Username change request is required"
            );
        }

        if (
                request.getNewUsername() == null ||
                        !USERNAME_PATTERN.matcher(
                                request.getNewUsername().trim()
                        ).matches()
        ) {

            throw badRequest(
                    "Username must contain 3-50 letters, " +
                            "numbers or underscores"
            );
        }

        String newUsername =
                request.getNewUsername().trim();

        String currentPassword =
                request.getCurrentPassword();

        if (
                currentPassword == null ||
                        currentPassword.isBlank() ||
                        currentPassword.getBytes(
                                StandardCharsets.UTF_8
                        ).length > 72
        ) {

            throw badRequest(
                    "A valid current password is required"
            );
        }

        // ========================================
        // LOCK CURRENT IDENTITY
        // ========================================

        Identity identity =
                baseMapper.lockIdentity(id);

        if (
                identity == null ||
                        !Boolean.TRUE.equals(identity.getIsActive())
        ) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account unavailable"
            );
        }

        // ========================================
        // VERIFY CURRENT PASSWORD
        // ========================================

        if (
                !passwordEncoder.matches(
                        currentPassword,
                        identity.getPassword()
                )
        ) {

            throw badRequest(
                    "Current password is incorrect"
            );
        }

        // ========================================
        // REJECT UNCHANGED USERNAME
        // ========================================

        if (
                newUsername.equals(
                        identity.getUsername()
                )
        ) {

            throw badRequest(
                    "New username must be different " +
                            "from your current username"
            );
        }

        // ========================================
        // VERIFY USER PROFILE EXISTS
        // ========================================

        if (baseMapper.countUserProfile(id) != 1) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Complete your user profile before " +
                            "changing your username"
            );
        }

        // ========================================
        // CHECK USERNAME AVAILABILITY
        // ========================================

        Long existingCount = lambdaQuery()

                .eq(
                        Identity::getUsername,
                        newUsername
                )

                .ne(
                        Identity::getId,
                        id
                )

                .count();

        if (existingCount > 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username is already taken"
            );
        }

        // ========================================
        // UPDATE BOTH DATABASE TABLES
        // ========================================

        try {

            int identityUpdated =
                    baseMapper.updateIdentityUsername(
                            id,
                            newUsername
                    );

            if (identityUpdated != 1) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Unable to update identity username"
                );
            }

            int profileUpdated =
                    baseMapper.updateProfileUsername(
                            id,
                            newUsername
                    );

            if (profileUpdated != 1) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Unable to synchronize profile username"
                );
            }

        } catch (DuplicateKeyException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username is already taken"
            );
        }

        // ========================================
        // UPDATE IN-MEMORY IDENTITY
        // ========================================

        identity.setUsername(newUsername);

        // ========================================
        // GENERATE UPDATED AUTHENTICATION TOKEN
        // ========================================

        IdentityResponse response =
                toIdentityResponse(identity);

        response.setAccessToken(
                generateToken(identity)
        );

        response.setTokenType("Bearer");

        response.setExpiresIn(expiration);

        return response;
    }


    private String generateToken(Identity identity) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(String.valueOf(identity.getId()))
                .audience(List.of(audience))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiration))
                .id(UUID.randomUUID().toString())
                .claim("username", identity.getUsername())
                .claim("email", identity.getEmail())
                .claim("role", identity.getRole())
                .build();

        JwsHeader header = JwsHeader
                .with(SignatureAlgorithm.RS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    // ========================================
    // Registration Validation
    // ========================================

    private void validateRegisterRequest(
            RegisterRequest request
    ) {

        if (request == null) {
            throw badRequest("Registration request is required");
        }

        if (request.getUsername() == null ||
                !USERNAME_PATTERN.matcher(
                        request.getUsername().trim()
                ).matches()) {

            throw badRequest(
                    "Username must contain 3-50 letters, " +
                            "numbers or underscores"
            );
        }

        if (request.getEmail() == null ||
                request.getEmail().trim().length() > 254 ||
                !EMAIL_PATTERN.matcher(
                        request.getEmail().trim()
                ).matches()) {

            throw badRequest("Invalid email address");
        }

        String password = request.getPassword();

        if (password == null || password.isBlank()
                || password.length() < 8) {

            throw badRequest(
                    "Password must contain at least 8 characters"
            );
        }

        if (password.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw badRequest(
                    "Password must not exceed 72 UTF-8 bytes"
            );
        }
    }

    // ========================================
    // Login Validation
    // ========================================

    private void validateLoginRequest(LoginRequest request) {

        if (request == null) {
            throw badRequest("Login request is required");
        }

        if (request.getUsernameOrEmail() == null ||
                request.getUsernameOrEmail().isBlank() ||
                request.getUsernameOrEmail().trim().length() > 254) {

            throw badRequest("Invalid username or email");
        }

        if (request.getPassword() == null ||
                request.getPassword().isBlank()) {

            throw badRequest("Password is required");
        }

        if (request.getPassword().getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw badRequest("Invalid password length");
        }
    }

    // ========================================
    // Validation Exception
    // ========================================

    private ResponseStatusException badRequest(
            String message
    ) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }

    // ========================================
    // Convert Entity to Response DTO
    // ========================================

    private IdentityResponse toIdentityResponse(
            Identity identity
    ) {

        IdentityResponse response = new IdentityResponse();

        response.setId(identity.getId());
        response.setUsername(identity.getUsername());
        response.setEmail(identity.getEmail());
        response.setRole(identity.getRole());

        return response;
    }
}