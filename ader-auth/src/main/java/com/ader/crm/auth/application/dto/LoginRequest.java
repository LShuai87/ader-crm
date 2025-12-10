package com.ader.crm.auth.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Login Request")
public class LoginRequest {
    @NotBlank
    @Schema(description = "Username", example = "admin")
    private String username;

    @NotBlank
    @Schema(description = "Password", example = "123456")
    private String password;

    @Schema(description = "Device Info", example = "Chrome 114 on Windows 10")
    private String deviceInfo;

    @Schema(hidden = true)
    private String ipAddress;

    @Schema(hidden = true)
    private String userAgent;
}
