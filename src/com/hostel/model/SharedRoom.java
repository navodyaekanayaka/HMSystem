package com.hostel.model;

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