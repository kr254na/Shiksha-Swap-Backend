package com.shikshaSwap.Shiksha.Swap.identity.service;

import com.shikshaSwap.Shiksha.Swap.identity.dto.*;
import com.shikshaSwap.Shiksha.Swap.identity.enums.Role;
import com.shikshaSwap.Shiksha.Swap.identity.exception.PageNotFoundException;
import com.shikshaSwap.Shiksha.Swap.identity.exception.TeacherNotFoundException;
import com.shikshaSwap.Shiksha.Swap.identity.exception.UserNotFoundException;
import com.shikshaSwap.Shiksha.Swap.identity.model.TeachingProfile;
import com.shikshaSwap.Shiksha.Swap.identity.model.User;
import com.shikshaSwap.Shiksha.Swap.identity.repository.UserRepo;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserService {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Transactional
    public User updateProfile(String username, ProfileUpdateRequest request) {
        User user = userRepo.findByUsername(username);
        if (user == null) throw new UserNotFoundException("User not found");
        if (request.firstName() != null) user.setFirstName(request.firstName());
        if (request.lastName() != null) user.setLastName(request.lastName());
        if (request.phone() != null) user.setPhone(request.phone());
        if (request.gender() != null) user.setGender(request.gender());
        if (request.dob() != null) user.setDob(request.dob());
        if (request.address() != null) user.setAddress(request.address());
        return userRepo.save(user);
    }

    public User getByUsername(String username) {
        return userRepo.findByUsername(username);
    }

    public String saveProfilePic(String username, MultipartFile file) {
        return null;
    }

    @Transactional
    public void createTeachingProfile(String username) {
        User user = userRepo.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        if (user.getTeachingProfile() != null) {
            throw new IllegalStateException("Teaching profile is already active for this user.");
        }
        TeachingProfile teachingProfile = new TeachingProfile();
        teachingProfile.setUser(user);
        teachingProfile.setRating(0.0f);
        user.setRole(Role.ROLE_TEACHER);
        user.setTeachingProfile(teachingProfile);
        userRepo.save(user);
    }

    @Transactional
    public TeachingProfileResponse updateTeachingProfile(String username, TeachingProfileRequest request) {
        User user = userRepo.findByUsername(username);
        if (user == null) throw new UsernameNotFoundException("User not found");
        TeachingProfile profile = user.getTeachingProfile();
        if (profile == null) {
            throw new IllegalStateException("Please activate your teaching profile first.");
        }
        profile.setQualification(request.qualification());
        profile.setBibliography(request.bibliography());
        User updatedUser = userRepo.save(user);
        return new TeachingProfileResponse(
                updatedUser.getTeachingProfile().getQualification(),
                updatedUser.getTeachingProfile().getBibliography(),
                updatedUser.getTeachingProfile().getDemoVideoUrl(),
                updatedUser.getTeachingProfile().getRating()
        );
    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepo.findByUsername(username);
        if (user == null) throw new UsernameNotFoundException("User not found");
        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw new BadCredentialsException("Current password is incorrect");
        }
        if (!request.newPassword().equals(request.confirmNewPassword())) {
            throw new IllegalArgumentException("New passwords do not match");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
    }

    @Transactional
    public UserResponse getPublicProfile(String username) {
        User user = userRepo.findByUsername(username);
        if((user == null) || (!user.getRole().equals(Role.ROLE_TEACHER))) {
            throw new TeacherNotFoundException("No such teacher exists");
        }
        return new UserResponse(
                user.getFirstName(), user.getLastName(), user.getUsername(),
                user.getGender(), user.getDob(), user.getRole(),
                user.getTeachingProfile(), user.getProfilePicUrl());
    }

    @Transactional
    public void deleteUser(String username) {
        User user = userRepo.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        if (user.getProfilePicUrl() != null) {
            deleteFileFromDisk(user.getProfilePicUrl());
        }
        userRepo.delete(user);
    }

    private void deleteFileFromDisk(String filePath) {
    }

    public Page<UserResponse> getPublicTeachers(Pageable pageable) {
        Page<User> teacherPage = userRepo.findByRole(Role.ROLE_TEACHER, pageable);
        if (pageable.getPageNumber() >= teacherPage.getTotalPages() && teacherPage.getTotalPages() > 0) {
            throw new PageNotFoundException("Page " + pageable.getPageNumber() + " does not exist");
        }
        return teacherPage.map(user -> {
            TeachingProfile profile = user.getTeachingProfile();
            return new UserResponse(
                    user.getFirstName(), user.getLastName(),
                    user.getUsername(), user.getGender(), user.getDob(),
                    user.getRole(), user.getTeachingProfile(), user.getProfilePicUrl()
            );
        });
    }

    @Transactional
    public String saveDemoVideo(String username, MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("Please select a video to upload");
        }
        return "Video Uploaded";
    }

    @Transactional
    public void deleteTeachingProfile(String username) {
        User user = userRepo.findByUsername(username);
        if (user == null) throw new UsernameNotFoundException("User not found: "+username);
        if (user.getTeachingProfile() != null) {
            //deleteFile(user.getTeachingProfile().getDemoVideoUrl());
            user.setTeachingProfile(null);
            user.setRole(Role.ROLE_LEARNER);
            userRepo.save(user);
        }
    }
}
