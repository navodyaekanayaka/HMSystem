
package com.hostel.service;

import com.hostel.dao.AllocationDAO;
import com.hostel.dao.RoomDAO;
import com.hostel.exception.DuplicateRecordException;
import com.hostel.exception.InvalidInputException;
import com.hostel.exception.RoomFullException;
import com.hostel.model.SharedRoom;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class RoomAllocationService {

    private final RoomDAO roomDAO;
    private final AllocationDAO allocationDAO;

    public RoomAllocationService() {
        this.roomDAO = new RoomDAO();
        this.allocationDAO = new AllocationDAO();
    }

    public List<SharedRoom> getAllRooms() throws SQLException {
        return roomDAO.getAllRooms();
    }

    public List<SharedRoom> getRoomsByTier(String sharedTier)
            throws SQLException {
        return roomDAO.getRoomsByTier(sharedTier);
    }

    public List<String> getOccupiedBedsInRoom(String roomNo)
            throws SQLException {
        return allocationDAO.getOccupiedBedNumbers(roomNo);
    }

    public boolean allocateStudentToRoom(
            String studentId,
            String roomNo,
            String bedNumber,
            LocalDate checkInDate,
            LocalDate expectedCheckout)
            throws SQLException, InvalidInputException,
            DuplicateRecordException, RoomFullException {

        // Validate required inputs
        if (studentId == null || studentId.trim().isEmpty()
                || roomNo == null || roomNo.trim().isEmpty()
                || bedNumber == null || bedNumber.trim().isEmpty()) {

            throw new InvalidInputException(
                    "Student ID, Room No, and Bed Number are required.");
        }

        // Validate dates
        if (checkInDate == null || expectedCheckout == null
                || !expectedCheckout.isAfter(checkInDate)) {

            throw new InvalidInputException(
                    "Expected checkout date must be after check-in date.");
        }

        studentId = studentId.trim();
        roomNo = roomNo.trim();
        bedNumber = bedNumber.trim();

        // Check existing allocation
        if (allocationDAO.hasActiveAllocation(studentId)) {
            throw new DuplicateRecordException(
                    "Student already has an active allocation.");
        }

        // Find room
        SharedRoom room = roomDAO.getRoomByNo(roomNo);

        if (room == null || !room.isActive()) {
            throw new InvalidInputException(
                    "Room does not exist or is inactive.");
        }

        // Validate bed number
                // Validate bed number
        if (!bedNumber.matches("B[0-9]+")) {
            throw new InvalidInputException(
                    "Bed number must be in B1 format.");
        }

        int bedNo = Integer.parseInt(
                bedNumber.substring(1));

        if (bedNo < 1 || bedNo > room.getTotalBeds()) {
            throw new InvalidInputException(
                    "Invalid bed number for this room.");
        }

        // Check room capacity
        if (!room.hasAvailableBed()) {
            throw new RoomFullException(
                    "Room has no available beds.");
        }

        // Check selected bed
        if (allocationDAO.isBedOccupied(roomNo, bedNumber)) {
            throw new DuplicateRecordException(
                    "Selected bed is already occupied.");
        }

        // Allocate bed
        room.allocateBed();

        boolean created = allocationDAO.createAllocation(
                studentId,
                roomNo,
                bedNumber,
                checkInDate,
                expectedCheckout,
                "ACTIVE"
        );

        if (created) {
            roomDAO.updateRoomOccupancyAndStatus(
                    room.getRoomNo(),
                    room.getOccupiedBeds(),
                    room.getStatus()
            );
        }

        return created;
    }

    public boolean releaseStudentRoom(String studentId)
            throws SQLException, InvalidInputException {

        if (studentId == null || studentId.trim().isEmpty()) {
            throw new InvalidInputException(
                    "Student ID is required.");
        }

        studentId = studentId.trim();

        String roomNo =
                allocationDAO.getActiveRoomNoByStudent(studentId);

        if (roomNo == null) {
            throw new InvalidInputException(
                    "No active allocation found for this student.");
        }

        boolean updated =
                allocationDAO.updateAllocationStatusByStudent(
                        studentId, "VACATED");

        if (updated) {
            SharedRoom room = roomDAO.getRoomByNo(roomNo);

            if (room != null) {
                room.releaseBed();

                roomDAO.updateRoomOccupancyAndStatus(
                        room.getRoomNo(),
                        room.getOccupiedBeds(),
                        room.getStatus()
                );
            }
        }

        return updated;
    }
}
