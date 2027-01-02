package com.hostel.model;

import com.hostel.exception.RoomFullException;

public class FourBedSharedRoom extends SharedRoom {

    public FourBedSharedRoom(String roomNo, String blockName, int occupiedBeds,
                             double baseMonthlyFee, String status, boolean active) {
        super(roomNo, blockName, "FOUR_BED", 4, occupiedBeds, baseMonthlyFee, status, active);
    }

    @Override
    public double calculateMonthlyFee() {
        return getBaseMonthlyFee();
    }

    @Override
    public void allocateBed(String studentId, String bedNo) throws RoomFullException {
        if (getAvailableBeds() <= 0) {
            throw new RoomFullException("Room " + getRoomNo() + " is already full.");
        }
    }

    @Override
    public void releaseBed(String studentId, String bedNo) {
    }
}