package com.gympro.repository;

import com.gympro.model.*;

import java.util.*;

// Shows how the gym system's info is saved and loaded
public interface GymRepository {

    // loads the saved info
    GymData load();

    // saves the current gym info
    void save(GymData data);

    // groups each info needed to for storing
    record GymData(
            List<Member> members,
            List<CheckIn> checkIns,
            List<Payment> payments,
            List<ActivityHistory> activities
    ) {
    }
}
