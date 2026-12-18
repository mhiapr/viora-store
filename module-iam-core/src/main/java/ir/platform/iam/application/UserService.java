package ir.platform.iam.application;

import ir.platform.shared.kernel.i18n.Messages;

import ir.platform.iam.contracts.dto.ChangePasswordRequest;
import ir.platform.iam.contracts.dto.UpdateProfileRequest;
import ir.platform.iam.contracts.dto.UserPhotoResponse;
import ir.platform.iam.contracts.dto.UserSummary;
import ir.platform.iam.domain.model.User;
import ir.platform.iam.domain.model.UserPhoto;
import ir.platform.iam.infrastructure.persistence.UserPhotoJpaRepository;
import ir.platform.iam.infrastructure.persistence.UserJpaRepository;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import ir.platform.shared.kernel.exception.ConflictException;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import ir.platform.shared.kernel.exception.UnauthorizedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private static final int MAX_PHOTOS = 3;

    private final UserJpaRepository users;
    private final UserPhotoJpaRepository photos;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserJpaRepository users,
                       UserPhotoJpaRepository photos,
                       PasswordEncoder passwordEncoder) {
        this.users = users;
        this.photos = photos;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UserSummary getProfile(UUID userId) {
        return IamMapper.toSummary(requireUser(userId));
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return users.count();
    }

    @Transactional
    public UserSummary updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = requireUser(userId);
        if (request.email() != null) {
            String email = request.email().isBlank() ? null : request.email().trim();
            if (email != null && !email.equalsIgnoreCase(user.getEmail()) && users.existsByEmail(email)) {
                throw new ConflictException("Email already registered", "EMAIL_ALREADY_REGISTERED");
            }
            user.setEmail(email);
        }
        if (request.displayName() != null) {
            user.setDisplayName(request.displayName().isBlank() ? null : request.displayName().trim());
        }
        if (request.avatarUrl() != null) {
            user.setAvatarUrl(request.avatarUrl().isBlank() ? null : request.avatarUrl().trim());
        }
        users.save(user);
        return IamMapper.toSummary(user);
    }

    @Transactional(readOnly = true)
    public List<UserPhotoResponse> listPhotos(UUID userId) {
        return photos.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(UserService::toPhotoResponse)
                .toList();
    }

    @Transactional
    public UserPhotoResponse addPhoto(UUID userId, String url) {
        requireUser(userId);
        if (photos.countByUserId(userId) >= MAX_PHOTOS) {
            throw new BusinessRuleViolationException(
                    Messages.get("user.photo.limit", MAX_PHOTOS),
                    "PHOTO_LIMIT_REACHED");
        }
        UserPhoto photo = new UserPhoto();
        photo.setUserId(userId);
        photo.setUrl(url.trim());
        return toPhotoResponse(photos.save(photo));
    }

    @Transactional
    public void deletePhoto(UUID userId, UUID photoId) {
        UserPhoto photo = photos.findById(photoId)
                .filter(item -> item.getUserId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Photo not found"));
        photos.delete(photo);
    }

    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request) {
        User user = requireUser(userId);
        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        users.save(user);
    }

    private User requireUser(UUID userId) {
        return users.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private static UserPhotoResponse toPhotoResponse(UserPhoto photo) {
        return new UserPhotoResponse(photo.getId(), photo.getUrl(), photo.getCreatedAt());
    }
}
