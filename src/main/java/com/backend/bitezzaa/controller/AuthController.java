package com.backend.bitezzaa.controller;

import com.backend.bitezzaa.dto.*;
import com.backend.bitezzaa.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Autowired
    private com.cloudinary.Cloudinary cloudinary;

    @Autowired
    private com.backend.bitezzaa.repository.UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        return ResponseEntity.ok(authService.registerUser(signupRequest));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<AuthResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest verifyOtpRequest) {
        return ResponseEntity.ok(authService.verifyOtp(verifyOtpRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.authenticateUser(loginRequest));
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleLogin(@Valid @RequestBody com.backend.bitezzaa.dto.GoogleLoginRequest googleLoginRequest) {
        return ResponseEntity.ok(authService.googleLogin(googleLoginRequest));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody java.util.Map<String, String> request) {
        String email = request.get("email");
        authService.forgotPassword(email);
        java.util.Map<String, String> response = new java.util.HashMap<>();
        response.put("message", "Password reset code sent to your email.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody java.util.Map<String, String> request) {
        String email = request.get("email");
        String token = request.get("token");
        String newPassword = request.get("newPassword");
        authService.resetPassword(email, token, newPassword);
        java.util.Map<String, String> response = new java.util.HashMap<>();
        response.put("message", "Password has been successfully reset. You can now login.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<AuthResponse> getProfile(Authentication authentication) {
        String email = authentication.getName();
        AuthResponse profile = authService.getUserProfile(email);
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/profile/update")
    public ResponseEntity<AuthResponse> updateProfile(Authentication authentication, @RequestBody UpdateProfileRequest request) {
        String email = authentication.getName();
        AuthResponse updatedProfile = authService.updateUserProfile(email, request);
        return ResponseEntity.ok(updatedProfile);
    }

    @PostMapping("/profile/upload-avatar")
    public ResponseEntity<?> uploadAvatar(org.springframework.security.core.Authentication authentication,
                                          @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(java.util.Map.of("error", "Please select a valid image file."));
            }

            com.cloudinary.Cloudinary manualCloudinary = new com.cloudinary.Cloudinary(com.cloudinary.utils.ObjectUtils.asMap(
                    "cloud_name", "dfytyohxg",
                    "api_key", "952639637456791",
                    "api_secret", "TZnPCi5qk43F3jHoMmzcr88NIKk"
            ));

            java.util.Map uploadResult = manualCloudinary.uploader().upload(file.getBytes(), com.cloudinary.utils.ObjectUtils.emptyMap());
            String secureImageUrl = (String) uploadResult.get("secure_url");

            String email = authentication.getName();
            com.backend.bitezzaa.entity.AppUser user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            user.setAvatarUrl(secureImageUrl);
            userRepository.save(user);

            java.util.Map<String, String> response = new java.util.HashMap<>();
            response.put("avatarUrl", secureImageUrl);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(java.util.Map.of("error", "Image upload failed: " + e.getMessage()));
        }
    }
}