
package com.tetraxchange.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tetraxchange.common.User;
import com.tetraxchange.user.dto.request.CreateUserRequest;
import com.tetraxchange.user.dto.request.UpdateUserRequest;
import com.tetraxchange.user.dto.response.PublicUserResponse;
import com.tetraxchange.user.dto.response.UserResponse;
import com.tetraxchange.user.mapper.UserMapper;
import com.tetraxchange.user.service.IUserService;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class UserServiceImpl
        extends ServiceImpl<UserMapper, User>
        implements IUserService {

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[+0-9()\\-\\s]{5,20}$");

    // ========================================
    // Uploaded Profile Picture Path
    // ========================================

    private static final Pattern MEDIA_AVATAR_PATTERN =
            Pattern.compile(
                    "^/api/media/" +
                            "[0-9a-f]{8}-" +
                            "[0-9a-f]{4}-" +
                            "[0-9a-f]{4}-" +
                            "[0-9a-f]{4}-" +
                            "[0-9a-f]{12}\\.(jpg|png)$"
            );

    // ========================================
    // Create User Profile
    // ========================================

    @Override
    @Transactional
    public UserResponse createUser(
            Integer identityId,
            String username,
            String email,
            CreateUserRequest request
    ) {

        validateIdentityId(identityId);

        if (username == null || username.isBlank()
                || username.length() > 50
                || email == null || email.isBlank()
                || email.length() > 254) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated identity information"
            );
        }

        validateCreateRequest(request);

        User existingUser = lambdaQuery()
                .eq(User::getIdentityId, identityId)
                .one();

        if (existingUser != null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User profile already exists"
            );
        }

        User user = new User();

        user.setIdentityId(identityId);
        user.setUsername(username.trim());

        user.setEmail(
                email.trim().toLowerCase(Locale.ROOT)
        );

        user.setFirstName(
                request.getFirstName().trim()
        );

        user.setLastName(
                request.getLastName().trim()
        );

        user.setPhoneNumber(
                normalizeOptional(request.getPhoneNumber())
        );

        user.setBio(
                normalizeOptional(request.getBio())
        );

        try {

            if (!save(user)) {

                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Failed to create user profile"
                );
            }

        } catch (DuplicateKeyException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User profile already exists"
            );
        }

        return toUserResponse(user);
    }

    // ========================================
    // Get Own User Profile
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserProfile(
            Integer identityId
    ) {

        User user = findByIdentityId(identityId);

        return toUserResponse(user);
    }

    // ========================================
    // Find Public User Profile
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public PublicUserResponse findById(Integer id) {

        if (id == null || id <= 0) {

            throw badRequest("Invalid user ID");
        }

        User user = baseMapper.selectById(id);

        if (user == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        return toPublicUserResponse(user);
    }

    // ========================================
    // Find Public User Profiles
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public List<PublicUserResponse> findAll() {

        return lambdaQuery()
                .orderByAsc(User::getId)
                .last("LIMIT 100")
                .list()
                .stream()
                .map(this::toPublicUserResponse)
                .toList();
    }

    // ========================================
    // Update Own User Profile
    // ========================================

    @Override
    @Transactional
    public UserResponse updateUser(
            Integer identityId,
            UpdateUserRequest request
    ) {

        validateUpdateRequest(request);

        User user = findByIdentityId(identityId);

        boolean hasChanges =
                request.getFirstName() != null
                        || request.getLastName() != null
                        || request.getPhoneNumber() != null
                        || request.getBio() != null
                        || request.getAvatarUrl() != null;

        if (!hasChanges) {

            throw badRequest(
                    "At least one profile field is required"
            );
        }

        lambdaUpdate()

                .eq(User::getId, user.getId())

                .eq(User::getIdentityId, identityId)

                .set(
                        request.getFirstName() != null,
                        User::getFirstName,
                        normalizeOptional(
                                request.getFirstName()
                        )
                )

                .set(
                        request.getLastName() != null,
                        User::getLastName,
                        normalizeOptional(
                                request.getLastName()
                        )
                )

                .set(
                        request.getPhoneNumber() != null,
                        User::getPhoneNumber,
                        normalizeOptional(
                                request.getPhoneNumber()
                        )
                )

                .set(
                        request.getBio() != null,
                        User::getBio,
                        normalizeOptional(
                                request.getBio()
                        )
                )

                // Supports uploaded images,
                // external URLs and avatar removal.

                .set(
                        request.getAvatarUrl() != null,
                        User::getAvatarUrl,
                        normalizeOptional(
                                request.getAvatarUrl()
                        )
                )

                .update();

        return toUserResponse(
                findByIdentityId(identityId)
        );
    }

    // ========================================
    // Find User by Identity ID
    // ========================================

    private User findByIdentityId(Integer identityId) {

        validateIdentityId(identityId);

        User user = lambdaQuery()
                .eq(User::getIdentityId, identityId)
                .one();

        if (user == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User profile not found"
            );
        }

        return user;
    }

    // ========================================
    // Validate Identity ID
    // ========================================

    private void validateIdentityId(Integer identityId) {

        if (identityId == null || identityId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated identity"
            );
        }
    }

    // ========================================
    // Validate Create Request
    // ========================================

    private void validateCreateRequest(
            CreateUserRequest request
    ) {

        if (request == null) {

            throw badRequest(
                    "User profile request is required"
            );
        }

        validateName(
                request.getFirstName(),
                "First name"
        );

        validateName(
                request.getLastName(),
                "Last name"
        );

        validatePhoneNumber(
                request.getPhoneNumber()
        );

        validateBio(request.getBio());
    }

    // ========================================
    // Validate Update Request
    // ========================================

    private void validateUpdateRequest(
            UpdateUserRequest request
    ) {

        if (request == null) {

            throw badRequest(
                    "Update request is required"
            );
        }

        if (request.getFirstName() != null) {

            validateName(
                    request.getFirstName(),
                    "First name"
            );
        }

        if (request.getLastName() != null) {

            validateName(
                    request.getLastName(),
                    "Last name"
            );
        }

        validatePhoneNumber(
                request.getPhoneNumber()
        );

        validateBio(request.getBio());

        validateAvatarUrl(request.getAvatarUrl());
    }

    // ========================================
    // Validate Name
    // ========================================

    private void validateName(
            String name,
            String fieldName
    ) {

        if (name == null || name.isBlank()
                || name.trim().length() > 50) {

            throw badRequest(
                    fieldName +
                            " must contain 1-50 characters"
            );
        }

        if (name.chars().anyMatch(
                Character::isISOControl
        )) {

            throw badRequest(
                    fieldName +
                            " contains invalid characters"
            );
        }
    }

    // ========================================
    // Validate Phone Number
    // ========================================

    private void validatePhoneNumber(
            String phoneNumber
    ) {

        if (phoneNumber == null
                || phoneNumber.isBlank()) {

            return;
        }

        String value = phoneNumber.trim();

        long digitCount = value.chars()
                .filter(c -> c >= '0' && c <= '9')
                .count();

        if (!PHONE_PATTERN.matcher(value).matches()
                || digitCount < 5
                || digitCount > 15) {

            throw badRequest("Invalid phone number");
        }
    }

    // ========================================
    // Validate Bio
    // ========================================

    private void validateBio(String bio) {

        if (bio != null
                && bio.trim().length() > 500) {

            throw badRequest(
                    "Bio must not exceed 500 characters"
            );
        }
    }

    // ========================================
    // Validate Avatar URL
    // ========================================

    private void validateAvatarUrl(String avatarUrl) {

        // Null means preserve the current avatar.
        // Empty string means remove the avatar.

        if (avatarUrl == null || avatarUrl.isBlank()) {

            return;
        }

        String value = avatarUrl.trim();

        if (value.length() > 2048) {

            throw badRequest(
                    "Avatar URL must not exceed 2048 characters"
            );
        }

        // ========================================
        // Option 1: Uploaded Profile Picture
        // ========================================

        // Accept only valid internal media paths.
        // Example: /api/media/{uuid}.png

        if (MEDIA_AVATAR_PATTERN.matcher(value).matches()) {

            return;
        }

        // ========================================
        // Option 2: External Avatar URL
        // ========================================

        try {

            URI uri = URI.create(value);

            String scheme = uri.getScheme();

            if (scheme == null
                    || (!scheme.equalsIgnoreCase("http")
                    && !scheme.equalsIgnoreCase("https"))
                    || uri.getHost() == null
                    || uri.getUserInfo() != null) {

                throw badRequest("Invalid avatar URL");
            }

        } catch (IllegalArgumentException exception) {

            throw badRequest("Invalid avatar URL");
        }
    }

    // ========================================
    // Normalize Optional Fields
    // ========================================

    private String normalizeOptional(String value) {

        if (value == null || value.isBlank()) {

            return null;
        }

        return value.trim();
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
    // Convert to Private User Response
    // ========================================

    private UserResponse toUserResponse(User user) {

        UserResponse response = new UserResponse();

        response.setId(user.getId());
        response.setIdentityId(user.getIdentityId());
        response.setUsername(user.getUsername());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setBio(user.getBio());
        response.setAvatarUrl(user.getAvatarUrl());

        return response;
    }

    // ========================================
    // Convert to Public User Response
    // ========================================

    private PublicUserResponse toPublicUserResponse(
            User user
    ) {

        PublicUserResponse response =
                new PublicUserResponse();

        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setBio(user.getBio());
        response.setAvatarUrl(user.getAvatarUrl());

        return response;
    }
}
