package com.hostel.model;

import com.hostel.exception.RoomFullException;

public interface Allocatable {
    boolean hasAvailableBed();
    int getAvailableBeds();
    void allocateBed() throws RoomFullException;
    void releaseBed();
    double calculateMonthlyFee();
}