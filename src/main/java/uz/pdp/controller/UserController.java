package uz.pdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.pdp.dto.response.ApiResponse;
import uz.pdp.dto.response.UserResponse;
import uz.pdp.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile() {
        UserResponse myProfile = userService.getMyProfile();
        return ResponseEntity.ok(ApiResponse.success("Profil ma'lumotlari", myProfile));
    }

    public record ProfileUpdate(@Size(max = 50) String firstName, @Size(max = 50) String lastName,
                                @Size(max = 20) String phone, @Email @Size(max = 100) String email,
                                String oldPassword, String password) {}

    public record AvatarUpdate(@NotBlank @Size(max = 500) String avatarUrl) {}

    public record PasswordUpdate(@NotBlank String oldPassword, @NotBlank String newPassword) {}

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateMyProfile(@Valid @RequestBody ProfileUpdate body) {
        UserResponse userResponse = userService.updateMyProfile(body.firstName(), body.lastName(),
                body.phone(), body.email(), body.oldPassword(), body.password());
        return ResponseEntity.ok(ApiResponse.success("Profil ma'lumotlari yangilandi", userResponse));
    }

    @PatchMapping("/me/avatar")
    public ResponseEntity<ApiResponse<UserResponse>> updateMyAvatar(@Valid @RequestBody AvatarUpdate body) {
        UserResponse updated = userService.updateMyAvatar(body.avatarUrl());
        return ResponseEntity.ok(ApiResponse.success("Profil rasmi yangilandi", updated));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody PasswordUpdate body) {
        userService.changePassword(body.oldPassword(), body.newPassword());
        return ResponseEntity.ok(ApiResponse.success("Parol muvaffaqiyatli o'zgartirildi"));
    }
}
