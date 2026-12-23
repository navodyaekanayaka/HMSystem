package com.hostel.model;

import com.hostel.exception.RoomFullException;

public class SixBedSharedRoom extends SharedRoom {

    public SixBedSharedRoom(String roomNo, String blockName, int occupiedBeds, double baseRate) {
        super(roomNo, blockName, 6, occupiedBeds, baseRate);
    }

    @Override
    public double calculateMonthlyFee() {
        return getBaseRate() * 0.85; // Lower per-bed rate for higher occupancy
    }

    @Override
    public void allocateBed(String studentId, String bedNo) throws RoomFullException {
        if (getAvailableBeds() <= 0) {
            throw new RoomFullException("Room " + getRoomNo() + " is already full.");
        }
    }

    @Override
    public void releaseBed(String studentId, String bedNo) {
        // Handled via AllocationDAO database update
    }
}