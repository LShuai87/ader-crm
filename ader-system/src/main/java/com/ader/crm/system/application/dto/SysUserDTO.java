package com.ader.crm.system.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Schema(description = "System User DTO")
public class SysUserDTO {
    
    @Schema(description = "User ID")
    private Long id;

    @Schema(description = "Username")
    private String username;
    
    @Schema(description = "Full Name")
    private String fullName;

    @Schema(description = "Email")
    private String email;
    
    @Schema(description = "Phone")
    private String phone;
    
    @Schema(description = "Timezone")
    private String timezone;
    
    @Schema(description = "Language")
    private String language;

    @Schema(description = "Status (true: Active, false: Locked/Disabled)")
    private Boolean status;

    @Schema(description = "Last Login Time")
    private LocalDateTime lastLoginTime;

    @Schema(description = "Roles")
    private Set<String> roles;
}
