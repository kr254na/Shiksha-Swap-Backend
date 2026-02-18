package com.shikshaSwap.Shiksha.Swap.identity.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Address {

    @Size(max = 255, message = "Street address is too long")
    private String street;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String state;

    @Size(max = 100)
    private String country;

    @Pattern(
            regexp = "^[a-zA-Z0-9 ]{3,10}$",
            message = "Please provide a valid postal code (3-10 characters)"
    )
    @Column(length = 6)
    private String pincode;
}