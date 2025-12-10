package org.example.scanpay.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.example.scanpay.auth.enums.Role;

@Data
@AllArgsConstructor
@Builder
public class LoginResponse {
    private String token;
    private Long id;
    private String name;
    private Role role;
}
