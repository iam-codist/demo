package com.example.demo.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("academicAccess")
public class AcademicAccess {
    public boolean allows(Authentication caller, String permission) {
        var authorities = caller.getAuthorities();
        boolean staff = authorities.stream().anyMatch(a ->
            a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_TEACHER"));
        boolean student = authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));
        boolean granted = authorities.stream().anyMatch(a -> a.getAuthority().equals("perm:" + permission));
        return granted && (staff || !student);
    }
}
