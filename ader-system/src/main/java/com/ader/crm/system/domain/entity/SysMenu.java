package com.ader.crm.system.domain.entity;

import com.ader.crm.framework.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_menus")
public class SysMenu extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long parentId;

    private String title;
    private String path;
    private String component;
    private String icon;
    private Integer sortOrder;

    @Enumerated(EnumType.STRING)
    private MenuType type;

    private String permission;

    public enum MenuType {
        MENU, BUTTON
    }
}
