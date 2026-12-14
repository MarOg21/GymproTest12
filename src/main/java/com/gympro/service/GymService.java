package com.gympro.service;

import com.gympro.model.*;
import com.gympro.repository.GymRepository;

import java.time.*;
import java.util.*;

// the main business logic of the system.
// handles the main operations and rules of the system.
public class GymService {
    private final GymRepository repository;
    private final List<Member> members;
    private final List<CheckIn> checkIns;
    private final List<Payment> payments;
    private final List<ActivityHistory> activities;

    // this constructor loads existing records.
    public GymService(GymRepository repository) {
        this.repository = Objects.requireNonNull(repository);
        GymRepository.GymData data = repository.load();
        members = new ArrayList<>(data.members());
        checkIns = new ArrayList<>(data.checkIns());
        payments = new ArrayList<>(data.payments());
        activities = new ArrayList<>(data.activities());
    }

    // returns registered members
    public List<Member> getMembers() {
        return List.copyOf(members);
    }

    // returns check in history
    public List<CheckIn> getCheckIns() {
        return List.copyOf(checkIns);
    }

    // returns payment records
    public List<Payment> getPayments() {
        return List.copyOf(payments);
    }

    // returns activity history
    public List<ActivityHistory> getActivities() {
        return List.copyOf(activities);
    }

    // checks for a member with the ID
    public Member findMember(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Please enter a member ID.");
        return members.stream().filter(m -> m.getId().equalsIgnoreCase(id.trim())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Sorry, member not found: " + id));
    }


    // registers a new member
    public Member register(
            String name,
            String email,
            String phone,
            String planName
    ) {
        // creates the chosen membership plan
        MembershipPlan plan = MembershipPlan.fromName(planName);
        Member member = new Member(
                nextMemberId(),
                name,
                email,
                phone,
                plan,
                null,
                false,
                false,
                false
        );

        // prevents email duplicity
        if (members.stream().anyMatch(m -> m.getEmail().equalsIgnoreCase(member.getEmail())))
            throw new IllegalArgumentException("Error: an existing account is already associated with this email.");
        members.add(member);
        recordActivity("REGISTER", member.getId(), "Registered as PENDING; requested plan: " + plan.getName());
        save();
        return member;
    }

    // generates an automatic member ID
    private String nextMemberId() {
        int max = 0;

        // loops through existing IDs
        for (Member m : members) {
            String id = m.getId();

            if (id.matches("M\\d+")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(1)));
                } catch (NumberFormatException ignored) {
                }
            }
        }

        // prevents crossing the maximum integer value
        if (max == Integer.MAX_VALUE) throw new IllegalStateException("Member ID limit has been reached.");

        //creates the ID which contains M0001 etc
        return String.format("M%04d", max + 1);
    }

    // Activates a registered member's membership
    public void activate(String id, String planName, int months) {
        Member member = findMember(id);
        MembershipPlan plan = MembershipPlan.fromName(planName);
        member.activate(plan, months);
        recordPayment(member, months, "Activation");
        recordActivity("ACTIVATE", member.getId(), "Plan " + plan.getName() + "; " + months + " month(s); expires " + member.getExpiryDate());
        save();
    }

    // freezing a membership
    public void freeze(String id) {
        Member member = findMember(id);
        member.freeze();
        recordActivity("FREEZE", member.getId(), "Membership frozen; expiry date is unchanged");
        save();
    }

    // unfreezing a membership
    public void unfreeze(String id) {
        Member member = findMember(id);
        member.unfreeze();
        recordActivity("UNFREEZE", member.getId(), "Membership unfrozen");
        save();
    }

    // renewing a membership
    public void renew(String id, String planName, int months) {

        Member member = findMember(id);

        // stores the old membership plan
        String oldPlan = member.getPlan().getName();

        // creates the new plan
        MembershipPlan newPlan =
                MembershipPlan.fromName(planName);

        // updates the plan and expiry date
        member.renew(newPlan, months);

        recordPayment(member, months, "Renewal");

        recordActivity(
                "RENEW",
                member.getId(),
                "Previous plan: " + oldPlan +
                        "; New plan: " + newPlan.getName() +
                        "; Duration: " + months + " month(s)" +
                        "; New expiry: " + member.getExpiryDate()
        );

        save();


    }

    // cancelling a membership
    public void cancel(String id) {
        Member member = findMember(id);
        member.cancel();
        recordActivity("CANCEL", member.getId(), "Permanently cancelled; held for records");
        save();
    }


    // records payment
    private void recordPayment(
            Member m,
            int months,
            String reason
    ) {

        // calculates the membership payment
        int amount = Math.multiplyExact(m.getPlan().getMonthlyPrice(), months);
        payments.add(new Payment(m.getId(), amount, reason + " (" + months + " month(s), " + m.getPlan().getName() + ")", LocalDateTime.now()));
        recordActivity("PAYMENT", m.getId(), "€" + amount + " — " + reason + " (demo only; no external payment processing is not supported)");
    }

    /**
     * A check-in period is just one local calendar day. No second successful check-in on the same day.
     * to avoid duplicity
     */
    public void checkIn(String id) {
        Member member = findMember(id);

        // only active members can be checked in
        if (member.getStatus() != Member.Status.ACTIVE)
            throw new IllegalArgumentException("Check-in denied: membership is " + member.getStatus() + ".");
        LocalDate today = LocalDate.now();

        // checks if the member has already been checked in for that day
        if (checkIns.stream().anyMatch(c -> c.memberId().equalsIgnoreCase(member.getId())
                && c.checkInTime().toLocalDate().equals(today)))
            throw new IllegalArgumentException("member has already checked in today, further check in has been denied.");
        checkIns.add(new CheckIn(member.getId(), LocalDateTime.now()));
        recordActivity("CHECK_IN", member.getId(), "Entry successful");
        save();
    }

    // records all successful activities
    private void recordActivity(String action, String id, String details) {
        activities.add(new ActivityHistory(LocalDateTime.now(), action, id, details));
    }

    // counts active members
    public long activeCount() {
        return members.stream().filter(m -> m.getStatus() == Member.Status.ACTIVE).count();
    }

    // counts pending members
    public long pendingCount() {
        return members.stream().filter(m -> m.getStatus() == Member.Status.PENDING).count();
    }

    // counts frozen members
    public long frozenCount() {
        return members.stream().filter(m -> m.getStatus() == Member.Status.FROZEN).count();
    }

    // counts expired members
    public long expiredCount() {
        return members.stream().filter(m -> m.getStatus() == Member.Status.EXPIRED).count();
    }

    // counts all permanently canceled members
    public long cancelledCount() {
        return members.stream().filter(m -> m.getStatus() == Member.Status.CANCELLED).count();
    }


    // calculates revenue recorded
    public int revenue() {
        return payments.stream().mapToInt(Payment::amountEuros).sum();
    }

    // saves all updated information.
    private void save() {
        repository.save(new GymRepository.GymData(members, checkIns, payments, activities));
    }
}
