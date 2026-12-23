package com.hostel.util;

import com.hostel.exception.InvalidInputException;

public class ValidationUtil {

    private static final String EMAIL_PATTERN = "^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    private static final String PHONE_PATTERN = "^0[0-9]{9}$";
    private static final String REGNO_PATTERN = "^[A-Za-z0-9/-]{4,20}$";

    public static void validateEmail(String email) throws InvalidInputException {
        if (email == null || !email.trim().matches(EMAIL_PATTERN)) {
            throw new InvalidInputException("Invalid email address.");
        }
    }

    public static void validatePhone(String phone) throws InvalidInputException {
        if (phone == null || !phone.trim().matches(PHONE_PATTERN)) {
            throw new InvalidInputException("Phone number must be 10 digits and start with 0.");
        }
    }

    public static void validateRegNo(String regNo) throws InvalidInputException {
        if (regNo == null || !regNo.trim().matches(REGNO_PATTERN)) {
            throw new InvalidInputException("Invalid registration number.");
        }
    }

    // Method overloading: same name, different parameters
    public static void validateNotEmpty(String value) throws InvalidInputException {
        validateNotEmpty(value, "This field");
    }

    public static void validateNotEmpty(String value, String fieldName) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
    }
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