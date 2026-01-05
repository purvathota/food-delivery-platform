package com.fooddelivery.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response object for successful authentication")
public class AuthResponse {
    @Schema(description = "JWT access token")
    private String token;

    @Schema(description = "User email address")
    private String email;

    @Schema(description = "User first name")
    private String firstName;

    @Schema(description = "User last name")
    private String lastName;

    @Schema(description = "Unique user ID")
    private Long userId;

    @Schema(description = "User roles")
    private java.util.Set<String> roles;
}
