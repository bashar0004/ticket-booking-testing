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
     * @throws IllegalArgumentException if the customer type is null, the order count is negative,
     *                                  or a NEW customer has {@value #LOYALTY_THRESHOLD} or more orders
     */
    public int calculateDiscountPercent(CustomerType customerType,
                                        int totalOrdersInLastYear,
                                        boolean subscribedToNewsletter) {
        validate(customerType, totalOrdersInLastYear);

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

    private static void validate(CustomerType customerType, int totalOrdersInLastYear) {
        if (customerType == null) {
            throw new IllegalArgumentException("customerType must not be null");
        }
        if (totalOrdersInLastYear < 0) {
            throw new IllegalArgumentException("totalOrdersInLastYear must not be negative");
        }
        if (customerType == CustomerType.NEW && isLoyal(totalOrdersInLastYear)) {
            throw new IllegalArgumentException("a NEW customer cannot have "
                    + LOYALTY_THRESHOLD + " or more orders");
        }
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

