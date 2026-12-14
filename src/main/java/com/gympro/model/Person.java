package com.gympro.model;

import com.gympro.interfaces.DisplayInfo;
// This is the parent class for members and receptionist.
public abstract class Person implements DisplayInfo {

    // Default info shared by every person
    private final String id;
    private final String name;
    private final String email;

    // Constructor for initializing personal infos
    protected Person(
            String id,
            String name,
            String email
    ) {

        // checks for validity of the details
        if (id == null || id.isBlank() || name == null || name.isBlank() || email == null || !email.contains("@"))
            throw new IllegalArgumentException("Please enter an ID, name, and a valid email.");
        this.id = id.trim();
        this.name = name.trim();
        this.email = email.trim();
    }

    // returns the ID
    public String getId() {
        return id;
    }

    // returns the name
    public String getName() {
        return name;
    }

    // returns the email
    public String getEmail() {
        return email;
    }

    @Override
    public abstract String displayInfo();
}
