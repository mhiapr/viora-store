package ir.platform.iam.api;

import ir.platform.iam.application.UserService;
import ir.platform.iam.contracts.dto.ChangePasswordRequest;
import ir.platform.iam.contracts.dto.UpdateProfileRequest;
import ir.platform.iam.contracts.dto.UploadPhotoRequest;
import ir.platform.iam.contracts.dto.UserPhotoResponse;
import ir.platform.iam.contracts.dto.UserSummary;
import ir.platform.shared.kernel.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/me")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<UserSummary> profile(Authentication authentication) {
        return ApiResponse.of(userService.getProfile(CurrentUser.id(authentication)));
    }

    @PutMapping
    public ApiResponse<UserSummary> updateProfile(Authentication authentication,
                                                  @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.of(userService.updateProfile(CurrentUser.id(authentication), request));
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(Authentication authentication,
                               @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(CurrentUser.id(authentication), request);
    }

    @GetMapping("/photos")
    public ApiResponse<List<UserPhotoResponse>> photos(Authentication authentication) {
        return ApiResponse.of(userService.listPhotos(CurrentUser.id(authentication)));
    }

    @PostMapping("/photos")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserPhotoResponse> uploadPhoto(Authentication authentication,
                                                      @Valid @RequestBody UploadPhotoRequest request) {
        return ApiResponse.of(userService.addPhoto(CurrentUser.id(authentication), request.url()));
    }

    @DeleteMapping("/photos/{photoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePhoto(Authentication authentication, @PathVariable UUID photoId) {
        userService.deletePhoto(CurrentUser.id(authentication), photoId);
    }
}
