package edu.course.booking;

/**
 * Calculates the discount percentage (0 to 15) for a customer.
 */
public class DiscountCalculator {

    public int calculateDiscountPercent(CustomerType customerType,
                                        int totalOrdersInLastYear,
                                        boolean subscribedToNewsletter) {
        int percent = 5; // every customer gets the base discount
        if (subscribedToNewsletter) {
            percent += 2;
        }
        switch (customerType) {
            case REGULAR -> percent += 3;
            case PREMIUM -> percent += 5;
            default -> { } // NEW: no bonus
        }
        if (totalOrdersInLastYear >= 10) {
            percent += 5; // loyalty bonus
        }
        return Math.min(percent, 15); // the discount can never exceed 15%
    }
}
