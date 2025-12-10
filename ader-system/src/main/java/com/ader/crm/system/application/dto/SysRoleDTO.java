package com.ader.crm.system.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.Set;

@Data
@Schema(description = "Role Data Transfer Object")
public class SysRoleDTO {
    
    @Schema(description = "Role ID", example = "1")
    private Long id;
    
    @Schema(description = "Role Name", example = "Admin")
    private String name;
    
    @Schema(description = "Role Code", example = "ADMIN")
    private String code;
    
    @Schema(description = "Role Description", example = "Administrator role with full permissions")
    private String description;
    
    @Schema(description = "Status", example = "true")
    private Boolean status;
    
    @Schema(description = "Menu IDs associated with the role")
    private Set<Long> menuIds;
    
    @Schema(description = "Permissions associated with the role")
    private Set<String> permissions;
}
