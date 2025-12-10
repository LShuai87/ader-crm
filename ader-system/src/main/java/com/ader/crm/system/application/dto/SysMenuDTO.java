package com.ader.crm.system.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "Menu Data Transfer Object")
public class SysMenuDTO {
    
    @Schema(description = "Menu ID", example = "1")
    private Long id;
    
    @Schema(description = "Parent Menu ID", example = "0")
    private Long parentId;
    
    @Schema(description = "Menu Title", example = "System Management")
    private String title;
    
    @Schema(description = "Menu Path", example = "/system")
    private String path;
    
    @Schema(description = "Frontend Component", example = "Layout")
    private String component;
    
    @Schema(description = "Menu Icon", example = "setting")
    private String icon;
    
    @Schema(description = "Sort Order", example = "1")
    private Integer sortOrder;
    
    @Schema(description = "Menu Type", example = "MENU", allowableValues = {"MENU", "BUTTON"})
    private String type;
    
    @Schema(description = "Permission Identifier", example = "SYSTEM:READ")
    private String permission;
    
    @Schema(description = "Child Menus")
    private List<SysMenuDTO> children = new ArrayList<>();
}
