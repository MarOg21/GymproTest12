package com.gympro.model;
// Stores Payment info
import java.time.LocalDateTime;

public record Payment(
        String memberId, // Who made the payment
        int amountEuros,
        String purpose, // purpose for the payment
        LocalDateTime timestamp
) {
}
