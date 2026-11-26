package com.regulatrack.enums;

/**
 * User roles for Role-Based Access Control (RBAC).
 * ROLE_ADMIN: System administration, user management, risk rules, watchlist, audit logs.
 * ROLE_BRANCH_OFFICER: Branch bank operator, customer KYC onboarding, transaction recording.
 * ROLE_COMPLIANCE_OFFICER: Alert investigation, remarks, status changes, regulatory reports.
 */
public enum RoleName {
    ROLE_ADMIN,
    ROLE_BRANCH_OFFICER,
    ROLE_COMPLIANCE_OFFICER
}
