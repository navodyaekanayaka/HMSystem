package com.hostel.model;

import com.hostel.exception.RoomFullException;

public interface Allocatable {
    boolean hasAvailableBed();
    int getAvailableBeds();
    void allocateBed() throws RoomFullException;
    void releaseBed();
    double calculateMonthlyFee();
    void allocateBed(String studentId, String bedNo) throws RoomFullException;
    void releaseBed(String studentId, String bedNo);
    int getAvailableBeds();
}