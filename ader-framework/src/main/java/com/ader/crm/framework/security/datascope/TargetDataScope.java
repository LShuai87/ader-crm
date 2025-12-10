package com.ader.crm.framework.security.datascope;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface TargetDataScope {
    Class<?> entity();
    String scope() default "SELF";
}
