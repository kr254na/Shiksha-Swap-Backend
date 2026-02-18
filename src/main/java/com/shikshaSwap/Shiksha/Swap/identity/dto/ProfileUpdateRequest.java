package com.shikshaSwap.Shiksha.Swap.identity.dto;

import com.shikshaSwap.Shiksha.Swap.identity.model.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

public record ProfileUpdateRequest(
        @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
        String firstName,
        @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
        String lastName,
        @Pattern(regexp = "^\\d{10}$", message = "Phone number must be exactly 10 digits")
        String phone,
        @Pattern(regexp = "^(Male|Female|Other|Prefer not to say)$", message = "Invalid gender selection")
        String gender,
        @Past(message = "Date of birth must be in the past")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dob,
        @Valid
        Address address
) {}