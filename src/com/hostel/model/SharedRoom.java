package com.hostel.model;

import com.hostel.exception.RoomFullException;

public abstract class SharedRoom implements Allocatable {
    private String roomNo;
    private String blockName;
    private String sharedTier;
    private int totalBeds;
    private int occupiedBeds;
    private double baseMonthlyFee;
    private String status;
    private boolean active;

    public SharedRoom(String roomNo, String blockName, String sharedTier,
                      int totalBeds, int occupiedBeds, double baseMonthlyFee,
                      String status, boolean active) {
        if (totalBeds <= 0 || occupiedBeds < 0 ||
        occupiedBeds > totalBeds || baseMonthlyFee < 0) {
    throw new IllegalArgumentException("Invalid room details.");
}
        this.roomNo = roomNo;
        this.blockName = blockName;
        this.sharedTier = sharedTier;
        this.totalBeds = totalBeds;
        this.occupiedBeds = occupiedBeds;
        this.baseMonthlyFee = baseMonthlyFee;
        this.status = status;
        this.active = active;
    }

    @Override
    public boolean hasAvailableBed() {
        return active && occupiedBeds < totalBeds;
    }

    @Override
    public int getAvailableBeds() {
        return Math.max(0, totalBeds - occupiedBeds);
    }

    @Override
    public void allocateBed() throws RoomFullException {
        if (!hasAvailableBed()) {
            throw new RoomFullException("Room " + roomNo + " has no available beds.");
        }
        occupiedBeds++;
        if (occupiedBeds == totalBeds) {
            status = "FULL";
        }
    }

    @Override
    public void releaseBed() {
        if (occupiedBeds > 0) {
            occupiedBeds--;
           if (active && "FULL".equals(status)) {
    status = "AVAILABLE";
}
            }
        }
    

    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }

    public String getBlockName() { return blockName; }
    public void setBlockName(String blockName) { this.blockName = blockName; }

    public String getSharedTier() { return sharedTier; }
    public void setSharedTier(String sharedTier) { this.sharedTier = sharedTier; }

    public int getTotalBeds() { return totalBeds; }
    public void setTotalBeds(int totalBeds) { this.totalBeds = totalBeds; }

    public int getOccupiedBeds() { return occupiedBeds; }
    public void setOccupiedBeds(int occupiedBeds) { this.occupiedBeds = occupiedBeds; }

    public double getBaseMonthlyFee() { return baseMonthlyFee; }
    public void setBaseMonthlyFee(double baseMonthlyFee) { this.baseMonthlyFee = baseMonthlyFee; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
public abstract class SharedRoom implements Allocatable {
    private String roomNo;
    private String blockName;
    private int totalBeds;
    private int occupiedBeds;
    private double baseRate;

    public SharedRoom(String roomNo, String blockName, int totalBeds, int occupiedBeds, double baseRate) {
        this.roomNo = roomNo;
        this.blockName = blockName;
        this.totalBeds = totalBeds;
        this.occupiedBeds = occupiedBeds;
        this.baseRate = baseRate;
    }

    public String getRoomNo() { return roomNo; }
    public String getBlockName() { return blockName; }
    public int getTotalBeds() { return totalBeds; }
    public int getOccupiedBeds() { return occupiedBeds; }
    protected double getBaseRate() { return baseRate; }

    @Override
    public int getAvailableBeds() {
        return totalBeds - occupiedBeds;
    }

    public abstract double calculateMonthlyFee();
}
