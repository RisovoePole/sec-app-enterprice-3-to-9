package org.example.support.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class SecurityAuditService {
    @PreAuthorize("hasRole('ADMIN')")
    public String adminOnlyPing() { return "admin-ok"; }
}
