package com.ader.crm.framework.security.datascope;

import com.ader.crm.framework.security.LoginUser;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.hibernate.Session;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class DataScopeAspect {

    private final EntityManager entityManager;

    @Before("@annotation(dataScope)")
    public void doBefore(TargetDataScope dataScope) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser)) {
            return;
        }

        LoginUser user = (LoginUser) authentication.getPrincipal();

        if ("SELF".equals(dataScope.scope())) {
            Session session = entityManager.unwrap(Session.class);
            session.enableFilter("dataScopeFilter")
                   .setParameter("currentUserId", user.getId());
            log.debug("Enabled dataScopeFilter for user {}", user.getId());
        }
    }
}
