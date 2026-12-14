package com.gympro.model;

// the receptionist class
public class Receptionist extends Person {
    // stores the staff role
    private final String role;

    // constructor to initialize info associated with receptionist
    public Receptionist(
            String id,
            String name,
            String email,
            String role
    ) {
        super(id, name, email);
        this.role = role;
    }

    // returns the role
    public String getRole() {
        return role;
    }

    // Displays the receptionist's name and role
    @Override
    public String displayInfo() {
        return getName() + " (" + role + ")";
    }
}
