package com.pantrypicks.claim;

/** A claim starts {@link #ACTIVE} and ends in exactly one of the others. */
public enum ClaimStatus {
    ACTIVE,
    COMPLETED,
    CANCELLED,
    NO_SHOW,
    REJECTED
}
