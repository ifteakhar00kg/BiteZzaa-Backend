package com.backend.bitezzaa.service;

import com.backend.bitezzaa.dto.*;
import com.backend.bitezzaa.entity.AppUser;
import com.backend.bitezzaa.enums.AppRole;
import com.backend.bitezzaa.repository.UserRepository;
import com.backend.bitezzaa.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.util.Properties;
import java.util.Random;
import java.util.UUID;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtTokenProvider tokenProvider;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private void sendOtpEmail(String toEmail, String otp, String subject, String body) {
        final String fromEmail = "game00kg@gmail.com";
        final String appPassword = "jgunhssoxageyfhh";
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, appPassword);
            }
        });
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail, "BiteZZaa"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("SMTP Authentication or Network failed: " + e.getMessage());
        }
    }

    @Transactional
    public AuthResponse registerUser(SignupRequest signupRequest) {
        String inputEmail = signupRequest.getEmail() != null ? signupRequest.getEmail().trim() : "";
        String inputPhone = signupRequest.getPhone() != null ? signupRequest.getPhone().trim() : "";
        String otp = String.format("%06d", new Random().nextInt(999999));
        boolean isResendRequest = "ResendDUMMYPass2026!".equals(signupRequest.getPassword());
        if (isResendRequest) {
            AppUser existingUser = userRepository.findByEmail(inputEmail)
                    .orElseThrow(() -> new RuntimeException("Account not found for resending OTP."));
            if (existingUser.isEnabled()) {
                throw new RuntimeException("Email is already verified! Please login.");
            }
            existingUser.setVerificationOtp(otp);
            existingUser.setOtpExpiry(LocalDateTime.now().plusMinutes(10));
            userRepository.save(existingUser);
            sendOtpEmail(existingUser.getEmail(), otp, "BiteZzaa Account Verification Code",
                    "Welcome to BiteZzaa!\n\nYour 6-digit verification code is: " + otp + "\n\nThis code will expire in 10 minutes.");
            return AuthResponse.builder().email(existingUser.getEmail()).fullName(existingUser.getFullName()).message("A fresh OTP verification code has been sent to your email.").build();
        }
        Optional<AppUser> existingEmail = userRepository.findByEmail(inputEmail);
        if (existingEmail.isPresent()) {
            AppUser user = existingEmail.get();
            if (user.isEnabled()) throw new RuntimeException("Email is already registered! Please login.");
            else userRepository.delete(user);
        }
        if (!inputPhone.isBlank()) {
            for (AppUser u : userRepository.findAll()) {
                if (u.getPhone() != null && u.getPhone().trim().equals(inputPhone)) {
                    if (u.isEnabled()) throw new RuntimeException("Phone number is already in use! Please try another.");
                    else userRepository.delete(u);
                }
            }
        }
        String userReferralCode = "BZ-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        AppUser referredBy = null;
        if (signupRequest.getReferralCode() != null && !signupRequest.getReferralCode().isBlank()) {
            referredBy = userRepository.findByReferralCode(signupRequest.getReferralCode()).orElse(null);
        }
        AppUser user = AppUser.builder()
                .email(inputEmail)
                .passwordHash(passwordEncoder.encode(signupRequest.getPassword()))
                .fullName(signupRequest.getFullName())
                .phone(inputPhone)
                .role(AppRole.CUSTOMER)
                .referralCode(userReferralCode)
                .referredBy(referredBy)
                .isEnabled(false)
                .verificationOtp(otp)
                .otpExpiry(LocalDateTime.now().plusMinutes(10))
                .build();
        userRepository.save(user);
        sendOtpEmail(inputEmail, otp, "BiteZzaa Account Verification Code", "Welcome to BiteZzaa!\n\nYour 6-digit verification code is: " + otp + "\n\nThis code will expire in 10 minutes.");
        return AuthResponse.builder().email(user.getEmail()).fullName(user.getFullName()).message("Registration successful. Please verify the OTP sent to your email.").build();
    }

    @Transactional
    public AuthResponse verifyOtp(VerifyOtpRequest request) {
        AppUser user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getOtpExpiry() == null || user.getOtpExpiry().isBefore(LocalDateTime.now())) throw new RuntimeException("OTP has expired!");
        if (user.getVerificationOtp() == null || !user.getVerificationOtp().equals(request.getOtp())) throw new RuntimeException("Invalid OTP code!");
        user.setEnabled(true);
        user.setVerificationOtp(null);
        user.setOtpExpiry(null);
        AppUser savedUser = userRepository.save(user);
        String token = tokenProvider.generateToken(savedUser.getEmail(), savedUser.getRole().name());
        return AuthResponse.builder().accessToken(token).userId(savedUser.getId().toString()).email(savedUser.getEmail()).fullName(savedUser.getFullName()).phone(savedUser.getPhone()).avatarUrl(savedUser.getAvatarUrl()).role(savedUser.getRole().name()).message("Account activated successfully!").build();
    }

    public AuthResponse authenticateUser(LoginRequest loginRequest) {
        AppUser user = userRepository.findByEmail(loginRequest.getEmail()).orElseThrow(() -> new RuntimeException("User not found with email: " + loginRequest.getEmail()));
        if (!user.isEnabled()) throw new RuntimeException("Please verify your email account first!");
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())) throw new RuntimeException("Invalid email or password!");
        String token = tokenProvider.generateToken(user.getEmail(), user.getRole().name());
        return AuthResponse.builder().accessToken(token).userId(user.getId().toString()).email(user.getEmail()).fullName(user.getFullName()).phone(user.getPhone()).avatarUrl(user.getAvatarUrl()).role(user.getRole().name()).build();
    }

    @Transactional
    public AuthResponse googleLogin(GoogleLoginRequest request) {
        try {
            com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier verifier = new com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier.Builder(new com.google.api.client.http.javanet.NetHttpTransport(), new com.google.api.client.json.gson.GsonFactory()).build();
            com.google.api.client.googleapis.auth.oauth2.GoogleIdToken idToken = verifier.verify(request.getIdToken());
            if (idToken == null) throw new RuntimeException("Invalid Google ID Token");
            com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            String name = (String) payload.get("name");
            String pictureUrl = (String) payload.get("picture");
            AppUser user = userRepository.findByEmail(email).orElseGet(() -> {
                String userReferralCode = "BZ-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                return userRepository.save(AppUser.builder().email(email).fullName(name).avatarUrl(pictureUrl).role(AppRole.CUSTOMER).referralCode(userReferralCode).isEnabled(true).build());
            });
            if (!user.isEnabled()) { user.setEnabled(true); userRepository.save(user); }
            String token = tokenProvider.generateToken(user.getEmail(), user.getRole().name());
            return AuthResponse.builder().accessToken(token).userId(user.getId().toString()).email(user.getEmail()).fullName(user.getFullName()).avatarUrl(user.getAvatarUrl()).role(user.getRole().name()).message("Google login successful").build();
        } catch (Exception e) { throw new RuntimeException("Google authentication failed: " + e.getMessage()); }
    }

    @Transactional
    public void forgotPassword(String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Account with this email does not exist."));
        String otp = String.format("%06d", new Random().nextInt(999999));
        user.setVerificationOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);
        sendOtpEmail(user.getEmail(), otp, "BiteZzaa Password Reset Request",
                "We received a request to reset your password.\n\nYour 6-digit password reset code is: " + otp + "\n\nIf you did not request this, please ignore this email. This code will expire in 10 minutes.");
    }

    @Transactional
    public void resetPassword(String email, String token, String newPassword) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Account with this email does not exist."));
        if (user.getOtpExpiry() == null || user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Reset code has expired! Please request a new one.");
        }
        if (user.getVerificationOtp() == null || !user.getVerificationOtp().equals(token)) {
            throw new RuntimeException("Invalid reset code!");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setVerificationOtp(null);
        user.setOtpExpiry(null);
        userRepository.save(user);
    }

    public AuthResponse getUserProfile(String email) {
        AppUser user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        return AuthResponse.builder().userId(user.getId().toString()).email(user.getEmail()).fullName(user.getFullName()).phone(user.getPhone()).avatarUrl(user.getAvatarUrl()).role(user.getRole().name()).build();
    }

    @Transactional
    public AuthResponse updateUserProfile(String email, UpdateProfileRequest request) {
        AppUser user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        userRepository.save(user);
        return AuthResponse.builder().userId(user.getId().toString()).email(user.getEmail()).fullName(user.getFullName()).phone(user.getPhone()).avatarUrl(user.getAvatarUrl()).role(user.getRole().name()).build();
    }
}