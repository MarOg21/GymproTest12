package com.gympro.model;

import java.time.LocalDate;

/**
 * Manages a member and its information
 * Along with its membership status information
 */
public class Member extends Person {
    public enum Status {
        PENDING,
        ACTIVE,
        FROZEN,
        EXPIRED,
        CANCELLED
    }

    /**
     * They are private attributes so they cannot be updated
     * or changed by another class.
     */
    private final String phone;
    private MembershipPlan plan;
    private LocalDate expiryDate;
    private boolean frozen;
    private boolean activated;
    private boolean cancelled;

    public Member(
            String id,
            String name,
            String email,
            String phone,
            MembershipPlan plan,
            LocalDate expiryDate,
            boolean frozen,
            boolean activated,
            boolean cancelled
    ) {

        super(id, name, email); // calls the constructor of the Person class to initialize inherited details.
        if (plan == null) throw new IllegalArgumentException("Please choose a plan!.");
        if (phone == null || !phone.trim().matches("[+0-9() .-]{7,25}"))
            throw new IllegalArgumentException("Please enter a valid phone number!.");
        if (activated && expiryDate == null)
            throw new IllegalArgumentException("Note: Activated memberships require an expiry date.");
        this.phone = phone.trim(); // removes unnecessary whitespace
        this.plan = plan;
        this.expiryDate = expiryDate;
        this.frozen = frozen;
        this.activated = activated;
        this.cancelled = cancelled;
    }


    public Member(
            String id,
            String name,
            String email,
            String phone,
            MembershipPlan plan,
            LocalDate expiryDate,
            boolean frozen
    ) {

        this(id, name, email, phone, plan, expiryDate, frozen, true, false);
    } // Calls the first constructor.

    public String getPhone() {
        return phone;
    }

    public MembershipPlan getPlan() {
        return plan;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public boolean isFrozen() {
        return frozen;
    }

    public boolean isActivated() {
        return activated;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public Status getStatus() {
        if (cancelled) return Status.CANCELLED;
        if (!activated) return Status.PENDING;
        if (expiryDate.isBefore(LocalDate.now())) return Status.EXPIRED;
        return frozen ? Status.FROZEN : Status.ACTIVE;
    }
//Handles errors
    public void activate(MembershipPlan newPlan, int months) {
        if (cancelled)
            throw new IllegalArgumentException("Note: cancelled memberships cannot be reactivated. Please register a new membership.");
        if (activated) throw new IllegalArgumentException("Membership has already been activated. Kindly use the Renew option instead.");
        if (months < 1 || months > 24) throw new IllegalArgumentException("Please choose a duration between 1 and 24 months period.");
        if (newPlan == null) throw new IllegalArgumentException("This field must not be empty. Please select a membership plan.");
        plan = newPlan;
        expiryDate = LocalDate.now().plusMonths(months);
        activated = true;
        frozen = false;
    }

    public void freeze() {
        if (getStatus() != Status.ACTIVE) throw new IllegalArgumentException("Note: only active memberships can be frozen.");
        frozen = true;
    }

    public void unfreeze() {
        if (getStatus() != Status.FROZEN)
            throw new IllegalArgumentException("Note: Only frozen and unexpired memberships can be unfrozen.");
        frozen = false;
    }

    public void renew(MembershipPlan newPlan, int months) {

        if (cancelled) {
            throw new IllegalArgumentException(
                    "Note: All cancelled memberships cannot be renewed."
            );
        }

        if (!activated) {
            throw new IllegalArgumentException(
                    "Please activate the membership before renewing."
            );
        }

        if (newPlan == null) {
            throw new IllegalArgumentException(
                    "Please select a membership plan."
            );
        }

        if (months < 1 || months > 24) {
            throw new IllegalArgumentException(
                    "Please choose a duration between 1 and 24 months period."
            );
        }

        LocalDate today = LocalDate.now();

        LocalDate start = expiryDate.isBefore(today)
                ? today
                : expiryDate;

// This then updates the membership plan
        this.plan = newPlan;

// This then extends the membership expiry date
        this.expiryDate = start.plusMonths(months);


    }

    public void cancel() {
        if (cancelled) throw new IllegalArgumentException("Membership has been permanently cancelled.");
        cancelled = true;
        frozen = false;
    }

    @Override
    public String displayInfo() {
        return getId() + " | " + getName() + " | " + plan.getName() + " | " + getStatus();
    }
}
