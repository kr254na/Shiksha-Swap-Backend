package com.shikshaSwap.Shiksha.Swap.identity.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.shikshaSwap.Shiksha.Swap.identity.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Entity
@Data
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Long id;
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50, message = "First name must be betwee n 2 to 50 characters")
    @Column(nullable = false, length = 50)
    private String firstName;
    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50, message = "Last name must be between 2 to 50 characters")
    @Column(nullable = false, length = 50)
    private String lastName;
    @NotBlank(message = "Username is required")
    @Column(unique = true, nullable = false, length = 50)
    private String username;
    @Column(nullable = true) // Allow null for OAuth users
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    @Email(message = "Please provide a valid email address")
    @NotBlank(message = "Email is required")
    @Column(unique = true, nullable = false)
    private String email;
    @Pattern(regexp = "^\\d{10}$", message = "Phone number must be exactly 10 digits")
    private String phone;
    @Pattern(
            regexp = "^(Male|Female|Other|Prefer not to say)$",
            message = "Gender must be Male, Female, Other, or Prefer not to say"
    )
    private String gender;
    @Column(length = 500)
    private String profilePicUrl;
    @Past(message = "Date of birth must be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dob;
    @Embedded
    @Valid
    private Address address;
    @NotNull(message = "Role is required")
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Role role;
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @Valid
    @JsonIgnore
    private TeachingProfile teachingProfile;
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @Valid
    @JsonIgnore
    private LearnerProfile learnerProfile;
}