package com.gympro.model;

//  this is the VIP membership Plan
public final class VIPPlan extends MembershipPlan {
    // returns the name of the plan
    @Override
    public String getName() {
        return "VIP";
    }

    // returns the price of the plan
    @Override
    public int getMonthlyPrice() {
        return 70;
    }

    // returns the benefits
    @Override
    public String getPlanBenefits() {
        return "All-access gym, unlimited group fitness classes, free sauna and priority support";
    }
}
