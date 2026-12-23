package com.sewer.complaint.entity;

public enum ComplaintStatus {
    SUBMITTED,
    IN_PROGRESS,
    RESOLVED;

    /** A complaint moves one step at a time: SUBMITTED, then IN_PROGRESS, then RESOLVED. */
    public boolean canChangeTo(ComplaintStatus next) {
        return next.ordinal() == this.ordinal() + 1;
    }
}
