package com.ader.crm.system.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User Page Response")
public class UserPageResponse {

    @Schema(description = "List of Users")
    private List<SysUserDTO> content;

    @Schema(description = "Current Page Number (0-indexed)")
    private int page;

    @Schema(description = "Page Size")
    private int size;

    @Schema(description = "Total Elements")
    private long totalElements;
}
