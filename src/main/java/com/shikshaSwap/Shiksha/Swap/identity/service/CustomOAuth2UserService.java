package com.shikshaSwap.Shiksha.Swap.identity.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.shikshaSwap.Shiksha.Swap.identity.dto.LoginResponse;
import com.shikshaSwap.Shiksha.Swap.identity.enums.Role;
import com.shikshaSwap.Shiksha.Swap.identity.exception.AuthenticationFailedException;
import com.shikshaSwap.Shiksha.Swap.identity.exception.InvalidOtpException;
import com.shikshaSwap.Shiksha.Swap.identity.model.LearnerProfile;
import com.shikshaSwap.Shiksha.Swap.identity.model.User;
import com.shikshaSwap.Shiksha.Swap.identity.repository.UserRepo;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UserRepo userRepo;
    @Autowired
    private JwtService jwtService;
    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String clientId;
    @Override
    @Transactional // Ensures user and profile are saved together
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // 1. Fetch user info from the provider (Google)
        OAuth2User oAuth2User = super.loadUser(userRequest);
        String email = oAuth2User.getAttribute("email");
        User user = userRepo.findByEmail(email);
        if (user == null) {
            user = registerNewOAuthUser(oAuth2User, email);
        } else {
            updateExistingOAuthUser(user, oAuth2User);
        }
        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority(user.getRole().name())),
                oAuth2User.getAttributes(),
                "email"
        );
    }

    public LoginResponse processGoogleUser(String idTokenString) {
        // 1. Verify the token with Google's libraries
        GoogleIdToken idToken =  verifyGoogleToken(idTokenString);
        GoogleIdToken.Payload payload = idToken.getPayload();
        String email = payload.getEmail();
        System.out.println(email);
        // 2. Your existing logic: find or register
        User user = userRepo.findByEmail(email);
        if (user == null) {
            user = registerNewOAuthUserFromPayload(payload);
            System.out.println("registered");
        }
        System.out.println("done");
        // 3. Generate your system's JWT for the Flutter app
        String jwt = jwtService.generateToken(user.getUsername());

        return new LoginResponse(jwt, user.getUsername(), user.getRole(), user.getProfilePicUrl());
    }

    private GoogleIdToken verifyGoogleToken(String idTokenString) {
        NetHttpTransport transport = new NetHttpTransport();
        JsonFactory jsonFactory = GsonFactory.getDefaultInstance();

        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(transport, jsonFactory)
                // Specify the CLIENT_ID of the app that accesses the backend
                .setAudience(Collections.singletonList(clientId+".apps.googleusercontent.com"))
                .build();

        try {
            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken == null) {
                throw new InvalidOtpException("Invalid Google Token");
            }
            return idToken;
        } catch (Exception e) {
            throw new AuthenticationFailedException("Google verification failed");
        }
    }

    private User registerNewOAuthUserFromPayload(GoogleIdToken.Payload payload) {
        User user = new User();
        // Extract info from Google Payload
        user.setEmail(payload.getEmail());
        user.setFirstName((String) payload.get("given_name"));
        user.setLastName((String) payload.get("family_name"));
        // Create a unique username based on email prefix
        String baseUsername = payload.getEmail().split("@")[0];
        user.setUsername(baseUsername + "_" + System.currentTimeMillis() % 1000);
        user.setRole(Role.ROLE_LEARNER); // Default role
        user.setProfilePicUrl((String) payload.get("picture"));
        // Initialize the default LearnerProfile
        LearnerProfile learnerProfile = new LearnerProfile();
        learnerProfile.setUser(user);
        user.setLearnerProfile(learnerProfile);
        return userRepo.save(user);
    }

    private User registerNewOAuthUser(OAuth2User oAuth2User, String email) {
        User user = new User();
        user.setEmail(email);
        user.setFirstName(oAuth2User.getAttribute("given_name"));
        user.setLastName(oAuth2User.getAttribute("family_name"));
        user.setUsername(email); // Standardized username as email
        user.setRole(Role.ROLE_LEARNER);
        user.setProfilePicUrl(oAuth2User.getAttribute("picture"));
        LearnerProfile profile = new LearnerProfile();
        profile.setUser(user);
        user.setLearnerProfile(profile);
        return userRepo.save(user); // Cascading saves both User and Profile
    }

    private void updateExistingOAuthUser(User existingUser, OAuth2User oAuth2User) {
        // Update profile picture if it has changed on Google
        String latestPic = oAuth2User.getAttribute("picture");
        if (latestPic != null && !latestPic.equals(existingUser.getProfilePicUrl())) {
            existingUser.setProfilePicUrl(latestPic);
            userRepo.save(existingUser);
        }
    }
}