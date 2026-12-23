package edu.course.booking;

/**
 * A customer's request to buy tickets for an event.
 *
 * @param customerId             identifies the customer
 * @param eventId                identifies the requested event
 * @param ticketQuantity         number of requested tickets (valid range: 1 to 5)
 * @param pricePerTicketInCents  price of one ticket in the smallest currency unit (must be &gt; 0);
 *                               for example 2500 represents 25.00 currency units
 * @param customerType           NEW, REGULAR or PREMIUM (used by the discount rules)
 * @param totalOrdersInLastYear  how many orders the customer made in the last year (used by the discount rules)
 * @param subscribedToNewsletter whether the customer subscribes to the newsletter (used by the discount rules)
 */
public record BookingRequest(String customerId,
                             String eventId,
                             int ticketQuantity,
                             int pricePerTicketInCents,
                             CustomerType customerType,
                             int totalOrdersInLastYear,
                             boolean subscribedToNewsletter) {
}
