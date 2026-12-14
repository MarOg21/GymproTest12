package com.gympro.model;

// Parent class for the membership plans needed in the gym system.
public abstract class MembershipPlan {

    //Every plan has a name
    public abstract String getName();
    // Returns the monthly price of the selected plans
    public abstract int getMonthlyPrice();
    // Returns the benefits
    public abstract String getPlanBenefits();


    // Shows the plans and prices
    @Override
    public String toString() {
        return getName() + " (€" + getMonthlyPrice() + "/month)";
    }

    // creates appropriate membership plans according to the name.
    public static MembershipPlan fromName(String name) {

        // Changes the names to uppercases
        return switch (name.toUpperCase()) {
            case "BASIC" -> new BasicPlan();
            case "PREMIUM" -> new PremiumPlan();
            case "VIP" -> new VIPPlan();
            default -> throw new IllegalArgumentException("This membership plan is unknown: " + name);
        };
    }
}
