package com.ader.crm.system.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "sys_login_log")
@EntityListeners(AuditingEntityListener.class)
public class SysLoginLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String username;

    private String ipAddress;

    private String location;

    private String userAgent;

    private String status; // SUCCESS, FAIL

    private String message;

    @CreatedDate
    private LocalDateTime loginTime;
}
