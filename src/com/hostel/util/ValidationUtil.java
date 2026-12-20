package com.hostel.util;

import com.hostel.exception.InvalidInputException;

public class ValidationUtil {
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String REG_NO_REGEX = "^[A-Z]{2}/[0-9]{4}/[0-9]{4}$";
    private static final String PHONE_REGEX = "^0[0-9]{9}$";

    public static void validateEmail(String email) throws InvalidInputException {
        if (email == null || !email.trim().matches(EMAIL_REGEX)) {
            throw new InvalidInputException("Invalid email format.");
        }
    }

    public static void validateRegNo(String regNo) throws InvalidInputException {
        if (regNo == null || !regNo.trim().toUpperCase().matches(REG_NO_REGEX)) {
            throw new InvalidInputException("Invalid Registration No. Expected format: CS/2026/0001");
        }
    }

    public static void validatePhone(String phone) throws InvalidInputException {
        if (phone == null || !phone.trim().matches(PHONE_REGEX)) {
            throw new InvalidInputException("Invalid phone number. Expected 10 digits starting with 0.");
        }
    }

    public static void validatePositiveAmount(double amount) throws InvalidInputException {
        if (amount <= 0) {
            throw new InvalidInputException("Amount must be greater than zero.");
        }
    }
}