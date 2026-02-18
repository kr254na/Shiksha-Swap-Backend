//package com.shikshaSwap.Shiksha.Swap.identity.dummy;
//
//import com.shikshaSwap.Shiksha.Swap.identity.enums.Role;
//import com.shikshaSwap.Shiksha.Swap.identity.model.*;
//import com.shikshaSwap.Shiksha.Swap.identity.repository.UserRepo;
//import lombok.RequiredArgsConstructor;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//import java.time.LocalDate;
//import java.util.stream.IntStream;
//
//@Component
//@RequiredArgsConstructor
//public class DataSeeder implements CommandLineRunner {
//
//    private final UserRepo userRepo;
//    private final PasswordEncoder passwordEncoder;
//
//    @Override
//    public void run(String... args) throws Exception {
//        if (userRepo.count() > 0) {
//            return;
//        }
//
//        User admin = new User();
//        admin.setFirstName("System");
//        admin.setLastName("Admin");
//        admin.setUsername("admin");
//        admin.setEmail("admin@shikshaswap.com");
//        admin.setPassword(passwordEncoder.encode("admin123"));
//        admin.setRole(Role.ROLE_ADMIN);
//        admin.setAddress(new Address("Main St", "Lucknow", "UP", "India", "226001"));
//        userRepo.save(admin);
//
//        IntStream.rangeClosed(1, 100).forEach(i -> {
//            User user = new User();
//            user.setFirstName("User" + i);
//            user.setLastName("Test");
//            user.setUsername("user" + i);
//            user.setEmail("user" + i + "@example.com");
//            user.setPassword(passwordEncoder.encode("password" + i));
//            user.setRole(Role.ROLE_LEARNER);
//            user.setDob(LocalDate.of(1995, 1, 1).plusDays(i));
//
//            Address addr = new Address("Street " + i, "City " + i, "State", "India", "11000" + (i % 9));
//            user.setAddress(addr);
//
//            LearnerProfile profile = new LearnerProfile();
//            profile.setUser(user);
//            profile.setLeadQuality("Standard");
//            user.setLearnerProfile(profile);
//
//            userRepo.save(user);
//        });
//
//        System.out.println("Successfully seeded 101 users into the database.");
//    }
//}