package com.nader.fit.fitapp.security;

import org.springframework.security.test.context.support.WithSecurityContext;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@WithSecurityContext(factory = WithMockCustomUserSecurityContextFactory.class)
public @interface WithMockCustomUser {
    String userId() default "test-user-id";
    String email() default "test@example.com";
    String fullName() default "Test User";
    String[] roles() default {"USER"};
}
