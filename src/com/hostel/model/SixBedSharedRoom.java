package com.hostel.model;

public class SixBedSharedRoom extends SharedRoom {

    public SixBedSharedRoom(String roomNo, String blockName, int occupiedBeds,
                            double baseMonthlyFee, String status, boolean active) {
        super(roomNo, blockName, "SIX_BED", 6, occupiedBeds, baseMonthlyFee, status, active);
    }

    @Override
    public double calculateMonthlyFee() {
        return getBaseMonthlyFee();
    }
}
