package com.hospital.smart_hospital.patterns.strategy;

/**
 * Concrete Strategy: Insurance Billing with 20% discount
 */
public class InsuranceBillingStrategy implements BillingStrategy {
    @Override
    public double calculateBill(double consultationFee, double treatmentCost) {
        double totalAmount = consultationFee + treatmentCost;
        return totalAmount * 0.8; // 20% discount for insurance
    }
}
