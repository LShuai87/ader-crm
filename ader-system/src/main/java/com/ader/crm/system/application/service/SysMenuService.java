package com.ader.crm.system.application.service;

import com.ader.crm.system.application.dto.SysMenuDTO;
import com.ader.crm.system.domain.entity.SysMenu;
import com.ader.crm.system.infrastructure.repository.SysMenuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysMenuService {

    private final SysMenuRepository menuRepository;

    public List<SysMenuDTO> getMenuTree() {
        List<SysMenu> allMenus = menuRepository.findByOrderBySortOrderAsc();
        return buildTree(allMenus);
    }

    private List<SysMenuDTO> buildTree(List<SysMenu> menus) {
        List<SysMenuDTO> dtoList = menus.stream().map(this::toDTO).collect(Collectors.toList());
        Map<Long, List<SysMenuDTO>> parentMap = dtoList.stream()
                .filter(m -> m.getParentId() != null)
                .collect(Collectors.groupingBy(SysMenuDTO::getParentId));
        
        dtoList.forEach(m -> m.setChildren(parentMap.getOrDefault(m.getId(), new ArrayList<>())));
        
        return dtoList.stream().filter(m -> m.getParentId() == null || m.getParentId() == 0).collect(Collectors.toList());
    }

    private SysMenuDTO toDTO(SysMenu menu) {
        SysMenuDTO dto = new SysMenuDTO();
        BeanUtils.copyProperties(menu, dto);
        dto.setType(menu.getType().name());
        return dto;
    }
    
    public List<SysMenu> findAllByIds(Iterable<Long> ids) {
        return menuRepository.findAllById(ids);
    }
}
