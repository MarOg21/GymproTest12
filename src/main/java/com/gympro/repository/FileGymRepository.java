package com.gympro.repository;

import com.gympro.model.*;

import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.util.*;

// responsible for loading and saving all the gym system's related info.

public class FileGymRepository implements GymRepository {

    // where the gym system's info is located
    private final Path file;

    // constructor to set the location of the file
    public FileGymRepository(Path file) {
        this.file = file;
    }

    /**
     * whenever the system starts,
     * load all saved info from the gym info
     */
    @Override
    public GymData load() {

        // checks for unsaved files and then initializes an empty record.
        if (!Files.exists(file))
            return new GymData(
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>()
            );

        //stores info that's read from the file
        Properties p = new Properties();

        // opens the file and loads it's properties.
        try (InputStream in = Files.newInputStream(file)) {
            p.load(in);

        } catch (IOException ex) {
            throw new IllegalStateException("Data Could not be read: " + ex.getMessage(), ex);
        }

        try {
            // This list is used to store all registered members.
            List<Member> members = new ArrayList<>();

            // loops through and recreates each member from the saved data
            for (int i = 0; i < Integer.parseInt(p.getProperty("members.count", "0")); i++) {

                // locates the saved properties for the members
                String z = "members." + i + ".";
                String expiry = p.getProperty(z + "expiry", "");

                //previous saved members are displayed as activated
                boolean activated = Boolean.parseBoolean(p.getProperty(z + "activated", "true"));

                // recreates the saved members with the saved details
                members.add(new Member(
                        p.getProperty(z + "id"),
                        p.getProperty(z + "name"),
                        p.getProperty(z + "email"),
                        p.getProperty(z + "phone", ""),
                        MembershipPlan.fromName(p.getProperty(z + "plan")),
                        expiry.isBlank() ? null : LocalDate.parse(expiry), Boolean.parseBoolean(p.getProperty(z + "frozen", "false")),
                        activated,
                        Boolean.parseBoolean(p.getProperty(z + "cancelled", "false"))));
            }
            // for storing check-in records
            List<CheckIn> checkIns = new ArrayList<>();
            for (int i = 0; i < Integer.parseInt(p.getProperty("checkins.count", "0")); i++)
                checkIns.add(new CheckIn(
                        p.getProperty("checkins." + i + ".id"),
                        LocalDateTime.parse(p.getProperty("checkins." + i + ".time"))));

            // for storing payment records
            List<Payment> payments = new ArrayList<>();
            for (int i = 0; i < Integer.parseInt(p.getProperty("payments.count", "0")); i++) {
                String z = "payments." + i + ".";
                payments.add(new Payment(
                        p.getProperty(z + "id"),
                        Integer.parseInt(p.getProperty(z + "amount")),
                        p.getProperty(z + "reason"),
                        LocalDateTime.parse(p.getProperty(z + "time"))));
            }
            // for storing activity history
            List<ActivityHistory> activities = new ArrayList<>();
            for (int i = 0; i < Integer.parseInt(p.getProperty("activities.count", "0")); i++) {
                String z = "activities." + i + ".";
                activities.add(new ActivityHistory(
                        LocalDateTime.parse(p.getProperty(z + "time")),
                        p.getProperty(z + "action"),
                        p.getProperty(z + "id"),
                        p.getProperty(z + "details")));
            }
            return new GymData(
                    members,
                    checkIns,
                    payments,
                    activities
            );
        } catch (RuntimeException ex) {
            throw new IllegalStateException("The saved data is invalid: " + ex.getMessage(), ex);
        }
    }

    // saves current gym info to the file
    @Override
    public void save(GymData data) {
        Properties p = new Properties();

        // stores number of registered members.
        p.setProperty("members.count", String.valueOf(data.members().size()));
        for (int i = 0; i < data.members().size(); i++) {
            Member m = data.members().get(i);
            String z = "members." + i + ".";
            p.setProperty(z + "id", m.getId());
            p.setProperty(z + "name", m.getName());
            p.setProperty(z + "email", m.getEmail());
            p.setProperty(z + "phone", m.getPhone());
            p.setProperty(z + "plan", m.getPlan().getName());
            p.setProperty(z + "expiry", m.getExpiryDate() == null ? "" : m.getExpiryDate().toString());
            p.setProperty(z + "frozen", String.valueOf(m.isFrozen()));
            p.setProperty(z + "activated", String.valueOf(m.isActivated()));
            p.setProperty(z + "cancelled", String.valueOf(m.isCancelled()));
        }
        // stores check in count
        p.setProperty("checkins.count", String.valueOf(data.checkIns().size()));
        for (int i = 0; i < data.checkIns().size(); i++) {
            CheckIn c = data.checkIns().get(i);
            String z = "checkins." + i + ".";
            p.setProperty(z + "id", c.memberId());
            p.setProperty(z + "time", c.checkInTime().toString());
        }
        // stores payment counts
        p.setProperty("payments.count", String.valueOf(data.payments().size()));
        for (int i = 0; i < data.payments().size(); i++) {
            Payment pay = data.payments().get(i);
            String z = "payments." + i + ".";
            p.setProperty(z + "id", pay.memberId());
            p.setProperty(z + "amount", String.valueOf(pay.amountEuros()));
            p.setProperty(z + "reason", pay.purpose());
            p.setProperty(z + "time", pay.timestamp().toString());
        }

        // stores number of activity records
        p.setProperty("activities.count", String.valueOf(data.activities().size()));
        for (int i = 0; i < data.activities().size(); i++) {
            ActivityHistory a = data.activities().get(i);
            String z = "activities." + i + ".";
            p.setProperty(z + "time", a.timestamp().toString());
            p.setProperty(z + "action", a.action());
            p.setProperty(z + "id", a.memberId());
            p.setProperty(z + "details", a.details());
        }
        // writes the info to the local file
        try {
            // finds the folder where the stored data is
            Path parent = file.toAbsolutePath().getParent();

            //if the folder does not exist, it creates it.
            Files.createDirectories(parent);

            //before saving is done, it creates a temporary file
            Path temp = Files.createTempFile(parent, "gympro-", ".tmp");

            // writes the gym info to the temporary file
            try (OutputStream out = Files.newOutputStream(temp)) {
                p.store(out, "GymPro local data");
            }
            try {
                // the old file gets replaced with the new one.
                Files.move(
                        temp,
                        file,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException ex) {

                // if atomic move isn't within reach, it does a default replacement.
                Files.move(
                        temp,
                        file,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Data could not be saved: " + ex.getMessage(), ex);
        }
    }
}
