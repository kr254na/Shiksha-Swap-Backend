package com.shikshaSwap.Shiksha.Swap.identity.controller;

import com.shikshaSwap.Shiksha.Swap.common.dto.ApiResponse;
import com.shikshaSwap.Shiksha.Swap.identity.dto.*;
import com.shikshaSwap.Shiksha.Swap.identity.model.User;
import com.shikshaSwap.Shiksha.Swap.identity.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<User>> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ProfileUpdateRequest request) {
        User user = userService.updateProfile(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated",user));
    }
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<User>> getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Profile fetched", user));
    }
    @PostMapping("/profile-pic")
    public ResponseEntity<ApiResponse<String>> uploadProfilePic(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("file") MultipartFile file) {
        String url = userService.saveProfilePic(userDetails.getUsername(), file);
        return ResponseEntity.ok(ApiResponse.success("Profile picture updated", url));
    }
    @PostMapping("/become-teacher")
    public ResponseEntity<ApiResponse<Void>> enableTeacherProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        userService.createTeachingProfile(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Teaching profile activated. Please fill in your qualifications."));
    }
    @PutMapping("/teaching-profile")
    public ResponseEntity<ApiResponse<TeachingProfileResponse>> updateTeacherInfo(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TeachingProfileRequest request) {
        TeachingProfileResponse teachingProfileResponse = userService.updateTeachingProfile(
                userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile profile uploaded successfully",
                teachingProfileResponse));
    }
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully"));
    }
    @GetMapping("/teachers/{username}")
    public ResponseEntity<ApiResponse<UserResponse>> getPublicTeacherProfile(
            @PathVariable String username) {
        UserResponse profile = userService.getPublicProfile(username);
        return ResponseEntity.ok(ApiResponse.success("Teacher profile fetched", profile));
    }
    @DeleteMapping("/profile")
    public ResponseEntity<ApiResponse<Void>> deleteAccount(
            @AuthenticationPrincipal UserDetails userDetails) {
        userService.deleteUser(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Account deleted permanently"));
    }
    @GetMapping("/teachers")
    public ResponseEntity<ApiResponse<PagedModel<UserResponse>>> getAllTeachers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("teachingProfile.rating").descending());
        return ResponseEntity.ok(ApiResponse.success("Teachers fetched",
                new PagedModel<>(userService.getPublicTeachers(pageable))));
    }
    @PostMapping("/teaching-profile/video")
    public ResponseEntity<ApiResponse<String>> uploadDemoVideo(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("file") MultipartFile file) {
        String videoUrl = userService.saveDemoVideo(userDetails.getUsername(), file);
        return ResponseEntity.ok(ApiResponse.success("Demo video uploaded successfully", videoUrl));
    }
    @DeleteMapping("/teaching-profile")
    public ResponseEntity<ApiResponse<Void>> removeTeachingProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        userService.deleteTeachingProfile(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Teaching profile removed. You are now a Learner only."));
    }
}
