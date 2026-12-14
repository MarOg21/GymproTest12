package com.gympro.model;

import java.time.LocalDateTime;

// Stores the memberId and the current date and time
// that a member was checked in.

public record CheckIn(
        String memberId,
        LocalDateTime checkInTime
) {
}
