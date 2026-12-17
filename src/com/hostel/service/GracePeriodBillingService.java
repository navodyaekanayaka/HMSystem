package com.hostel.service;

/**
 * දින 5ක සහන කාලයක් (Grace Period) ලබා දෙමින් ප්‍රමාද ගාස්තු ගණනය කරන Child Class එක.
 * OOP Concept: Inheritance & Method Overriding (@Override)
 */
public class GracePeriodBillingService extends BillingService {

    private static final int GRACE_PERIOD_DAYS = 5;

    @Override
    public double calculateLateFee(double amountDue, int overdueDays) {
        // පළමු දින 5 ඇතුළත ගෙවන්නේ නම් දඩ මුදල් අය නොකෙරේ
        if (overdueDays <= GRACE_PERIOD_DAYS) {
            return 0.0;
        }
        int chargeableDays = overdueDays - GRACE_PERIOD_DAYS;
        return chargeableDays * DAILY_LATE_RATE;
    }
}