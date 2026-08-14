package com.onlinestudy.user_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must not exceed 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must not exceed 50 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    // Nullable=Yes fields do not get @NotNull, but should be validated if provided
    @Size(max = 13, message = "Please enter valid phone number")
    @Size(min = 10, message = "Please enter valid phone number")
    @Pattern(regexp = "^\\+?[0-9\\s\\-\\(]+\\)?$", message = "Invalid phone number format")
    private String phoneNumber;
}
