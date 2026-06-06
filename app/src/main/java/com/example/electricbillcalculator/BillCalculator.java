package com.example.electricbillcalculator;

public class BillCalculator {

    public static double calculateTotalCharges(int unit) {
        double total;

        if (unit <= 200) {
            total = unit * 0.218;
        } else if (unit <= 300) {
            total = (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            total = (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }

        return total;
    }

    public static double calculateFinalCost(double totalCharges, int rebatePercentage) {
        return totalCharges - (totalCharges * rebatePercentage / 100.0);
    }
}