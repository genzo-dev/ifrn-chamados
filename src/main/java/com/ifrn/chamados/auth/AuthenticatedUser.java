package com.ifrn.chamados.auth;

import java.security.Principal;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.ifrn.chamados.common.enums.UserType;
import com.ifrn.chamados.users.Users;

public record AuthenticatedUser(Long id, String email, UserType role, Long departmentId, long credentialVersion)
        implements Principal {

    @Override
    public String getName() {
        return email;
    }

    static AuthenticatedUser from(Users user) {
        Long departmentId = user.getDepartment() == null ? null : user.getDepartment().getId();
        return new AuthenticatedUser(user.getId(), user.getEmail(), user.getUserType(), departmentId,
                user.getCredentialVersion());
    }

    public static AuthenticatedUser current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user) {
            return user;
        }
        throw new AuthenticationCredentialsNotFoundException("Autenticação obrigatória.");
    }

    public boolean matches(Users user) {
        return user.isEnabled() && id.equals(user.getId()) && email.equals(user.getEmail())
                && role == user.getUserType() && credentialVersion == user.getCredentialVersion();
    }
}
