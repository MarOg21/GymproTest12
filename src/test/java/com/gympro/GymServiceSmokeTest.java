package com.gympro;

import com.gympro.model.Member;
import com.gympro.service.GymService;
import com.gympro.repository.FileGymRepository;

import java.nio.file.*;

public class GymServiceSmokeTest {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("gympro-tests");
        Path file = dir.resolve("gympro.properties");
        try {
            GymService s = new GymService(new FileGymRepository(file));
            String first = s.register("Test Member", "test@example.com", "+49 151 12345678", "Premium").getId();
            ok(first.equals("M0001"), "auto-generated ID");
            ok(s.findMember(first).getPhone().equals("+49 151 12345678"), "phone number");
            ok(s.findMember(first).getStatus() == Member.Status.PENDING, "new members are pending");
            ok(s.getPayments().isEmpty(), "no charge until activation");
            denied(() -> s.checkIn(first), "check-in before activation");
            denied(() -> s.freeze(first), "freeze before activation");
            s.activate(first, "VIP", 3);
            ok(s.activeCount() == 1, "activation");
            ok(s.revenue() == 210, "activation payment amount and duration");
            ok(s.findMember(first).getExpiryDate() != null, "expiry assigned");
            denied(() -> s.activate(first, "Basic", 1), "cannot activate twice");
            s.checkIn(first);
            denied(() -> s.checkIn(first), "duplicate check-in same day");
            s.freeze(first);
            denied(() -> s.checkIn(first), "frozen member cannot enter");
            s.unfreeze(first);
            s.renew(first, "Premium", 2);
            ok(s.revenue() == 300, "renewal payment");
            ok(s.getActivities().stream().anyMatch(a -> a.action().equals("CHECK_IN")), "activity log");
            s.cancel(first);
            ok(s.cancelledCount() == 1, "permanent cancellation");
            denied(() -> s.checkIn(first), "cancelled member denied");
            denied(() -> s.unfreeze(first), "cancelled member cannot unfreeze");
            denied(() -> s.renew(first, "Premium", 1), "cancelled member cannot renew");
            GymService restored = new GymService(new FileGymRepository(file));
            ok(restored.getCheckIns().size() == 1, "history persisted");
            ok(restored.getPayments().size() == 2, "payments persisted");
            ok(restored.getActivities().size() == s.getActivities().size(), "activity report persisted");
            ok(restored.findMember(first).getStatus() == Member.Status.CANCELLED, "cancellation persisted");
            ok(restored.findMember(first).getPhone().equals("+49 151 12345678"), "phone persisted");
            String second = restored.register("Second Member", "second@example.com", "030 1234567", "Basic").getId();
            ok(second.equals("M0002"), "ID sequence survives restart");
            denied(() -> restored.register("Another", "second@example.com", "030 1234567", "Basic"), "duplicate email");
            ok(restored.pendingCount() == 1, "second member pending");
            System.out.println("PASS: registration, activation, payment, duration, expiry, no-duplicate check-ins, freeze/unfreeze, permanent cancellation, audit report and persistence");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(dir);
        }
    }

    private static void ok(boolean yes, String name) {
        if (!yes) throw new AssertionError("FAILED: " + name);
    }

    private static void denied(Runnable task, String name) {
        try {
            task.run();
            throw new AssertionError("Expected rejection: " + name);
        } catch (IllegalArgumentException expected) {
        }
    }
}
