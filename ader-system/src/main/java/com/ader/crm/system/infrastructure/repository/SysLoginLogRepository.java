package com.ader.crm.system.infrastructure.repository;

import com.ader.crm.system.domain.entity.SysLoginLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SysLoginLogRepository extends JpaRepository<SysLoginLog, Long> {
}
