package com.hostel.model;

public class FourBedSharedRoom extends SharedRoom {

    public FourBedSharedRoom(String roomNo, String blockName, int occupiedBeds,
                             double baseMonthlyFee, String status, boolean active) {
        super(roomNo, blockName,"FOUR_BED", 4, occupiedBeds, baseMonthlyFee, status, active);
    }

    @Override
    public double calculateMonthlyFee() {
        return getBaseMonthlyFee();
    }
}