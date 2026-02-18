package com.shikshaSwap.Shiksha.Swap.booking.enums;

public enum InquiryStatus {
    /**
     * The student has just posted the inquiry.
     * It is visible to all relevant tutors in their feed.
     */
    OPEN,

    /**
     * The student has selected a teacher.
     * The request is temporarily hidden from the public feed
     * while waiting for the teacher's platform fee payment.
     */
    SELECTION_IN_PROGRESS,

    /**
     * No tutor is selected for the inquiry within the timeframe..
     */
    EXPIRED
}