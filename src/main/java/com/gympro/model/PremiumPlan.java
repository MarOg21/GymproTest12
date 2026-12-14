package com.gympro.model;

// this is the premium plan for the gym system
public final class PremiumPlan extends MembershipPlan {

    // returns the name of the membership plan
    @Override
    public String getName() {
        return "Premium";
    }

    // reurns the monthly price
    @Override
    public int getMonthlyPrice() {
        return 45;
    }

    // returns the benefits
    @Override
    public String getPlanBenefits() {
        return "Gym floor and classes";
    }
}
