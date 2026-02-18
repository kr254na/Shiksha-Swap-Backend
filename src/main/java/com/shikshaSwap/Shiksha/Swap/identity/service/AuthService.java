package com.shikshaSwap.Shiksha.Swap.identity.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.shikshaSwap.Shiksha.Swap.identity.dto.*;
import com.shikshaSwap.Shiksha.Swap.identity.enums.Role;
import com.shikshaSwap.Shiksha.Swap.identity.exception.*;
import com.shikshaSwap.Shiksha.Swap.identity.model.LearnerProfile;
import com.shikshaSwap.Shiksha.Swap.identity.model.PasswordResetToken;
import com.shikshaSwap.Shiksha.Swap.identity.model.User;
import com.shikshaSwap.Shiksha.Swap.identity.repository.PasswordResetTokenRepo;
import com.shikshaSwap.Shiksha.Swap.identity.repository.UserRepo;
import com.shikshaSwap.Shiksha.Swap.identity.utility.UserPrincipal;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Random;

@Service
public class AuthService implements UserDetailsService
{
    @Autowired
    @Lazy
    private AuthenticationManager authenticationManager;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private PasswordResetTokenRepo tokenRepo;
    @Autowired
    private JavaMailSender mailSender;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepo.findByUsername(username);
        if(user == null)
        {
            throw new BadCredentialsException("Invalid username or password");
        }
        return new UserPrincipal(user);
    }

    @Transactional
    public RegistrationResponse registerUser(RegistrationRequest request) {
        // Check if email or username already exists
        if (userRepo.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException("Email is already registered");
        }
        if (userRepo.existsByUsername(request.username())) {
            throw new UserAlreadyExistsException("Username is already taken");
        }

        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.ROLE_LEARNER); // Default role

        LearnerProfile learnerProfile = new LearnerProfile();
        learnerProfile.setUser(user);
        user.setLearnerProfile(learnerProfile);

        userRepo.save(user);

        return new RegistrationResponse(
                user.getFirstName(),user.getLastName(),user.getUsername(),user.getPhone(),user.getEmail());
    }

    public LoginResponse authenticate(LoginRequest loginRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );
            User user = userRepo.findByUsername(loginRequest.getUsername());

            String token = jwtService.generateToken(user.getUsername());

            return new LoginResponse(
                    token,
                    user.getUsername(),
                    user.getRole(),
                    user.getProfilePicUrl()
            );

        } catch (AuthenticationException ex) {
            throw new AuthenticationFailedException(
                    "Invalid username or password"
            );
        }
    }

    @Transactional
    public void initiatePasswordReset(String email) {
        User user = userRepo.findByEmail(email);
        if (user == null) {
            throw new UserNotFoundException("User with this email does not exist.");
        }

        // Delete any existing tokens for this user
        tokenRepo.deleteByUser(user);
        tokenRepo.flush();
        // Generate 6-digit OTP
        SecureRandom secureRandom = new SecureRandom();
        String otp = String.format("%06d", secureRandom.nextInt(1000000));

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(otp);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(2)); // Valid for 2 mins
        tokenRepo.save(resetToken);

        sendOtpEmail(email, otp);
    }

    @Async
    private void sendOtpEmail(String email, String otp) {
        try {
            User user = userRepo.findByEmail(email);
            MimeMessage message = mailSender.createMimeMessage();
            message.setFrom(new InternetAddress("no-reply@shikshaswap.com", "Shiksha Swap Support"));
            message.setRecipients(MimeMessage.RecipientType.TO, email);
            message.setSubject("Password Reset OTP - Shiksha Swap");
            String htmlContent = "<h3>Hello "+user.getFirstName()+",</h3>" +
                    "<p>Your OTP for password reset is: <b>" + otp + "</b></p>" +
                    "<p>This code is valid for 2 minutes.</p>" +
                    "<br><i>Regards,<br>Shiksha Swap Team</i>";
            message.setContent(htmlContent, "text/html; charset=utf-8");
            mailSender.send(message);
        } catch (Exception e) {
            throw new EmailSendingException("Failed to send email! Please try again later");
        }
    }

    public void verifyPasswordResetOtp(String email, String otp) {
        PasswordResetToken token = tokenRepo.findByTokenAndUserEmail(otp, email)
                .orElseThrow(() -> new InvalidOtpException("Invalid OTP! Please check your mail"));

        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            tokenRepo.delete(token);
            throw new InvalidOtpException("Your OTP has expired! Please request a new one");
        }
    }

    @Transactional
    public void completePasswordReset(ResetPasswordRequest request) {
        PasswordResetToken token = tokenRepo.findByTokenAndUserEmail(request.otp(), request.email())
                .orElseThrow(() -> new InvalidOtpException("Invalid OTP! Please check your mail"));

        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            tokenRepo.delete(token);
            throw new InvalidOtpException("Your OTP has expired! Please request a new one");
        }

        // Update Password
        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepo.save(user);

        // Clean up: delete token after success
        tokenRepo.delete(token);
    }

}
