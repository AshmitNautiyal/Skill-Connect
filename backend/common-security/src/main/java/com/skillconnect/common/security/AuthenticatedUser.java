package com.skillconnect.common.security;

/**
 * Identity of the caller, extracted from a validated JWT.
 * Every service uses this as the Spring Security principal.
 */
public record AuthenticatedUser(Long id, String email, String name, String role) {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STUDENT = "STUDENT";

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
}
