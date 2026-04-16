package com.hospital.smart_hospital.patterns.strategy;

/**
 * Strategy Pattern - Used for different billing calculation strategies
 */
public interface BillingStrategy {
    double calculateBill(double consultationFee, double treatmentCost);
}
