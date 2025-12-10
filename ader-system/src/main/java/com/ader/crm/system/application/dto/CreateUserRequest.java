package com.ader.crm.system.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Create User Request")
public class CreateUserRequest {

    @NotBlank(message = "Name is required")
    @Schema(description = "Full Name", example = "John Doe")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Schema(description = "Email", example = "john.doe@example.com")
    private String email;

    @Schema(description = "Phone Number", example = "+1234567890")
    private String phone;

    @Schema(description = "Role Code", example = "USER")
    private String role;

    @Schema(description = "Timezone", example = "UTC")
    private String timezone;

    @Schema(description = "Language", example = "en-US")
    private String language;

    @Schema(description = "Status (true: Active, false: Locked/Disabled)", defaultValue = "true")
    private Boolean status = true;
}
