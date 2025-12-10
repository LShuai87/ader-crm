package com.ader.crm.auth.application.dto;

import com.ader.crm.system.application.dto.SysRoleDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
@Schema(description = "Authentication Response")
public class AuthResponse {
    @Schema(description = "Access Token")
    private String accessToken;

    @Schema(description = "Refresh Token")
    private String refreshToken;

    @Schema(description = "Expires In (ms)")
    private long expiresIn;

    @Schema(description = "User Info")
    private UserInfo user;

    @Data
    @Builder
    public static class UserInfo {
        private Long id;
        private String username;
        private Set<String> roles;
        private Set<String> permissions;
    }
}
