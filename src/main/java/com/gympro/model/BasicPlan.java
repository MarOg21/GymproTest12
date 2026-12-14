package com.gympro.model;

/**
 * Defines the basic plan choice in the gym system.
 * final prevents another class from extending this class.
 * Declares a membership fee.
 * Declares the benefits of the membership type.
 */
public final class BasicPlan extends MembershipPlan {
    @Override
    public String getName() {
        return "Basic";
    }

    @Override
    public int getMonthlyPrice() {
        return 25;
    }

    @Override
    public String getPlanBenefits() {
        return "Access to gym floor";
    }
}
