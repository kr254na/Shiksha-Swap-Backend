package com.shikshaSwap.Shiksha.Swap.identity.controller;

import com.shikshaSwap.Shiksha.Swap.common.dto.ApiResponse;
import com.shikshaSwap.Shiksha.Swap.identity.dto.*;
import com.shikshaSwap.Shiksha.Swap.identity.service.AuthService;
import com.shikshaSwap.Shiksha.Swap.identity.service.CustomOAuth2UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;
    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegistrationResponse>> register(@Valid @RequestBody RegistrationRequest request)
    {
        RegistrationResponse registrationResponse = authService.registerUser(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "User Registered successfully! Please log in",
                        registrationResponse ));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request)
    {
        LoginResponse response = authService.authenticate(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful",response));
    }

    @PostMapping("/forget-password")
    public ResponseEntity<ApiResponse<Void>> forgetPassword(@Valid @RequestBody ForgetPasswordRequest request) {
        authService.initiatePasswordReset(request.email());
        return ResponseEntity.ok(ApiResponse.success("OTP sent successfully to "+request.email()));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<Void>> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        authService.verifyPasswordResetOtp(request.email(), request.otp());
        return ResponseEntity.ok(ApiResponse.success("OTP verified successfully"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.completePasswordReset(request);
        return ResponseEntity.ok(ApiResponse.success("Your password has been reset successfully"));
    }

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<LoginResponse>> authenticateGoogleUser(
            @RequestBody GoogleLoginRequest request) {
        System.out.println(request.idToken());
        // The request contains the ID Token from Flutter
        LoginResponse response = customOAuth2UserService.processGoogleUser(request.idToken());

        return ResponseEntity.ok(ApiResponse.success("Google login successful", response));
    }
}
