package com.regulatrack.enums;

/**
 * Case lifecycle states for flagged alerts:
 * Lifecycle states: OPEN, UNDER_REVIEW, EXPIRED, CLEARED, ESCALATED.
 */
public enum AlertStatus {
    OPEN,
    UNDER_REVIEW,
    EXPIRED,
    CLEARED,
    ESCALATED;

    /**
     * Checks if transitioning from this status to newStatus is valid.
     * Note: Only scheduler sets EXPIRED; admin extension sets EXPIRED -> OPEN.
     */
    public boolean canTransitionTo(AlertStatus newStatus) {
        if (this == newStatus) {
            return true;
        }
        if (this == OPEN) {
            return newStatus == UNDER_REVIEW || newStatus == CLEARED || newStatus == ESCALATED || newStatus == EXPIRED;
        }
        if (this == UNDER_REVIEW) {
            return newStatus == CLEARED || newStatus == ESCALATED || newStatus == EXPIRED;
        }
        if (this == EXPIRED) {
            // Expired alerts can still be reviewed by the officer (CLEARED or ESCALATED), or re-opened by admin
            return newStatus == CLEARED || newStatus == ESCALATED || newStatus == OPEN;
        }
        // Terminal states (CLEARED, ESCALATED) cannot be changed
        return false;
    }
}
