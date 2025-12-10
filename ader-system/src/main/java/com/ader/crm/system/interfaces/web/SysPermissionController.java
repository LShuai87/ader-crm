package com.ader.crm.system.interfaces.web;

import com.ader.crm.common.api.Result;
import com.ader.crm.system.application.dto.SysMenuDTO;
import com.ader.crm.system.application.service.SysMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Permission Management", description = "Permission Metadata and Validation")
public class SysPermissionController {

    private final SysMenuService menuService;

    @GetMapping("/permissions/metadata")
    @Operation(summary = "Get Permission Metadata", description = "Get current user's permissions and menu tree")
    public Result<Map<String, Object>> getMetadata() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Set<String> permissions = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        
        List<SysMenuDTO> menus = menuService.getMenuTree(); 

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("permissions", permissions);
        metadata.put("menus", menus);
        
        return Result.success(metadata);
    }

    @PostMapping("/auth/check-permission")
    @Operation(summary = "Check Permission", description = "Check if current user has specific permission")
    public Result<Boolean> checkPermission(@RequestBody Map<String, String> payload) {
        String permission = payload.get("permission");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean hasPermission = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(permission));
        return Result.success(hasPermission);
    }

    @GetMapping("/get-menu-list-i18n")
    @Operation(summary = "Get Menu List (i18n)", description = "Return router menu list with i18n titles")
    public Map<String, Object> getMenuListI18n() {
        List<SysMenuDTO> menus = menuService.getMenuTree();
        List<Map<String, Object>> list = new ArrayList<>();
        for (SysMenuDTO m : menus) {
            if (!"MENU".equalsIgnoreCase(m.getType())) continue;
            list.add(toRoute(m, null));
        }
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        Map<String, Object> resp = new HashMap<>();
        resp.put("code", 0);
        resp.put("data", data);
        return resp;
    }

    private Map<String, Object> toRoute(SysMenuDTO m, String parentPath) {
        String fullPath = normalizePath(m.getPath(), parentPath);
        Map<String, Object> route = new HashMap<>();
        route.put("path", fullPath);
        route.put("name", buildRouteName(fullPath));
        route.put("component", parentPath == null ? "LAYOUT" : (m.getComponent() == null ? fullPath : m.getComponent()));
        Map<String, Object> meta = new HashMap<>();
        Map<String, String> title = new HashMap<>();
        title.put("zh_CN", m.getTitle());
        title.put("en_US", m.getTitle());
        meta.put("title", title);
        if (m.getIcon() != null) meta.put("icon", m.getIcon());
        route.put("meta", meta);

        List<Map<String, Object>> children = new ArrayList<>();
        for (SysMenuDTO c : m.getChildren()) {
            if (!"MENU".equalsIgnoreCase(c.getType())) continue;
            children.add(toRoute(c, fullPath));
        }
        if (!children.isEmpty()) {
            route.put("children", children);
            Map<String, Object> first = children.get(0);
            Object childPath = first.get("path");
            if (childPath instanceof String) {
                route.put("redirect", childPath);
            }
        }
        return route;
    }

    private String normalizePath(String path, String parentPath) {
        if (path == null) path = "";
        if (parentPath == null || parentPath.isEmpty()) {
            if (path.startsWith("/")) return path;
            return "/" + path;
        }
        if (path.startsWith("/")) return path;
        String base = parentPath.endsWith("/") ? parentPath.substring(0, parentPath.length() - 1) : parentPath;
        return base + "/" + path;
    }

    private String buildRouteName(String fullPath) {
        if (fullPath == null || fullPath.isEmpty()) return "";
        String[] parts = fullPath.split("/");
        List<String> segs = new ArrayList<>();
        for (String p : parts) {
            if (p == null || p.isEmpty()) continue;
            segs.add(p);
        }
        if (segs.isEmpty()) return "";
        if (segs.size() == 1) return segs.get(0);
        StringBuilder sb = new StringBuilder();
        for (String s : segs) {
            sb.append(Character.toUpperCase(s.charAt(0)));
            if (s.length() > 1) sb.append(s.substring(1));
        }
        return sb.toString();
    }
}
