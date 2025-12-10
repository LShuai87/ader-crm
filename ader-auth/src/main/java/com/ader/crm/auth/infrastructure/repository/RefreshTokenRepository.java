package com.ader.crm.auth.infrastructure.repository;

import com.ader.crm.auth.domain.entity.RefreshToken;
import com.ader.crm.system.domain.entity.SysUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    List<RefreshToken> findByUser(SysUser user);
    void deleteByTokenHash(String tokenHash);
    void deleteByUser(SysUser user);
}
