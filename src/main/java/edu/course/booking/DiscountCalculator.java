package edu.course.booking;

/**
 * Calculates the discount percentage (0 to 15) for a customer.
 *
 * <p>Rules: every customer gets a base discount; newsletter subscribers get a bonus; REGULAR and PREMIUM
 * customers get a customer-type bonus; customers with at least {@value #LOYALTY_THRESHOLD} orders in the
 * last year get a loyalty bonus. The total is capped at {@value #MAX_DISCOUNT} percent.
 */
public class DiscountCalculator {

    static final int BASE_DISCOUNT = 5;
    static final int NEWSLETTER_BONUS = 2;
    static final int REGULAR_BONUS = 3;
    static final int PREMIUM_BONUS = 5;
    static final int LOYALTY_BONUS = 5;
    static final int LOYALTY_THRESHOLD = 10;
    static final int MAX_DISCOUNT = 15;

    /**
     * @return the discount as a whole percentage from 0 to 15
     */
    public int calculateDiscountPercent(CustomerType customerType,
                                        int totalOrdersInLastYear,
                                        boolean subscribedToNewsletter) {
        int percent = BASE_DISCOUNT;
        if (subscribedToNewsletter) {
            percent += NEWSLETTER_BONUS;
        }
        percent += customerTypeBonus(customerType);
        if (isLoyal(totalOrdersInLastYear)) {
            percent += LOYALTY_BONUS;
        }
        return Math.min(percent, MAX_DISCOUNT);
    }

    private static int customerTypeBonus(CustomerType customerType) {
        return switch (customerType) {
            case NEW -> 0;
            case REGULAR -> REGULAR_BONUS;
            case PREMIUM -> PREMIUM_BONUS;
        };
    }

    private static boolean isLoyal(int totalOrdersInLastYear) {
        return totalOrdersInLastYear >= LOYALTY_THRESHOLD;
    }
}
