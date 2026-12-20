package com.hostel.model;

import com.hostel.exception.RoomFullException;

public interface Allocatable {
    void allocateBed(String studentId, String bedNo) throws RoomFullException;
    void releaseBed(String studentId, String bedNo);
    int getAvailableBeds();
}