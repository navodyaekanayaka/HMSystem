package com.hostel.service;


public class GracePeriodBillingService extends BillingService {

    private static final int GRACE_PERIOD_DAYS = 5;

    @Override
    public double calculateLateFee(double amountDue, int overdueDays) {
        
        if (overdueDays <= GRACE_PERIOD_DAYS) {
            return 0.0;
        }
        int chargeableDays = overdueDays - GRACE_PERIOD_DAYS;
        return chargeableDays * DAILY_LATE_RATE;
    }
}