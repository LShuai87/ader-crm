package com.ader.crm.system.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Change Password Request")
public class ChangePasswordRequest {

    @NotBlank
    @Schema(description = "Old Password", example = "123456")
    private String oldPassword;

    @NotBlank
    @Schema(description = "New Password", example = "newPassword123")
    private String newPassword;
}
