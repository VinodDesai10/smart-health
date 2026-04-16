package com.hospital.smart_hospital.patterns.strategy;

/**
 * Concrete Strategy: Standard Billing with no discount
 */
public class StandardBillingStrategy implements BillingStrategy {
    @Override
    public double calculateBill(double consultationFee, double treatmentCost) {
        return consultationFee + treatmentCost;
    }
}
