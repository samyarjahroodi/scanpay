package org.example.scanpay.merchant.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MerchantRegisterRequest {
    @NotBlank
    private String name;

    @Pattern(
            regexp = "^09\\d{9}$",
            message = "Invalid phone number"
    )
    private String phoneNumber;

    @Size(min = 8)
    private String password;

    @Email(message = "Invalid email format")
    @NotBlank
    private String email;
}
