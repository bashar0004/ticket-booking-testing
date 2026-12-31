package edu.course.booking;

import java.util.Objects;

/**
 * Processes ticket booking requests.
 *
 * <p>All collaborators are supplied through the constructor (dependency injection), so production code
 * can pass real implementations while unit tests pass test doubles.
 *
 * <p>Workflow: validate the request, check the event is not sold out, apply the customer's discount,
 * charge the final amount, record the booking, send the confirmation. Each step is only reached if the previous one succeeded, and every
 * outcome is reported through a {@link BookingResult}.
 */
public class BookingManager {

    static final int MIN_TICKETS = 1;
    static final int MAX_TICKETS = 5;

    private final IPaymentGateway paymentGateway;
    private final INotificationService notificationService;
    private final IEventRepository eventRepository;
    private final DiscountCalculator discountCalculator = new DiscountCalculator();

    /**
     * @throws NullPointerException if any dependency is null
     */
    public BookingManager(IPaymentGateway paymentGateway,
                          INotificationService notificationService,
                          IEventRepository eventRepository) {
        this.paymentGateway = Objects.requireNonNull(paymentGateway, "paymentGateway");
        this.notificationService = Objects.requireNonNull(notificationService, "notificationService");
        this.eventRepository = Objects.requireNonNull(eventRepository, "eventRepository");
    }

    /**
     * Processes a booking request.
     *
     * @param request the booking request (may be null, which is treated as invalid)
     * @return {@link BookingResult.Status#INVALID_REQUEST} (no dependency used),
     *         {@link BookingResult.Status#SOLD_OUT} (no payment, save or confirmation),
     *         {@link BookingResult.Status#PAYMENT_FAILED} (no save or confirmation), or
     *         {@link BookingResult.Status#SUCCESS} carrying the payment transaction id
     * @throws IllegalArgumentException if the customer information is rejected by
     *                                  {@link DiscountCalculator}; nothing is charged, saved or sent
     */
    public BookingResult processBooking(BookingRequest request) {
        if (!isValid(request)) {
            return BookingResult.invalidRequest();
        }
        if (eventRepository.isSoldOut(request.eventId())) {
            return BookingResult.soldOut();
        }
        long total = calculateFinalAmount(request);
        String transactionId;
        try {
            transactionId = paymentGateway.processPayment(request.customerId(), total);
        } catch (PaymentFailedException e) {
            return BookingResult.paymentFailed();
        }
        eventRepository.saveBooking(toBooking(request, total, transactionId));
        notificationService.sendConfirmation(request.customerId(), request.eventId(), transactionId);
        return BookingResult.success(transactionId);
    }

    private static boolean isValid(BookingRequest request) {
        return request != null
                && !isBlank(request.customerId())
                && !isBlank(request.eventId())
                && request.ticketQuantity() >= MIN_TICKETS
                && request.ticketQuantity() <= MAX_TICKETS
                && request.pricePerTicketInCents() > 0;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private long calculateFinalAmount(BookingRequest request) {
        long subtotal = (long) request.ticketQuantity() * request.pricePerTicketInCents();
        int discountPercent = discountCalculator.calculateDiscountPercent(request.customerType(),
                request.totalOrdersInLastYear(), request.subscribedToNewsletter());
        // Integer division: any fractional cent of the discount is discarded.
        long discount = subtotal * discountPercent / 100;
        return subtotal - discount;
    }

    private static Booking toBooking(BookingRequest request, long total, String transactionId) {
        return new Booking(request.customerId(), request.eventId(),
                request.ticketQuantity(), total, transactionId);
    }
}
