package com.ader.crm.framework.security;

import org.springframework.security.core.userdetails.UserDetails;

public interface LoginUser extends UserDetails {
    Long getId();
    String getTenantId();
}
