package com.gympro.model;

import java.time.LocalDateTime;

/**
 * Stores information about the actions done in the gym system.
 * Record is used to keep track of the activities or actions.
 */
public record ActivityHistory(
        LocalDateTime timestamp,
        String action,
        String memberId,
        String details)
{ }
