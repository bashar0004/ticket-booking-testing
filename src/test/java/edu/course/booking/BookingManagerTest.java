package edu.course.booking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;

class BookingManagerTest {

    private static final String CUSTOMER_ID = "C-100";
    private static final String EVENT_ID = "E-200";
    private static final String TRANSACTION_ID = "TX-300";

    private IPaymentGateway paymentGateway;
    private INotificationService notificationService;
    private IEventRepository eventRepository;
    private BookingManager bookingManager;

    /**
     * Builds a request with default customer information (NEW, 0 orders, no newsletter).
     * This customer gets the 5% base discount only, so 2500 per ticket is charged as 2375.
     */
    private static BookingRequest request(String customerId, String eventId, int quantity, int price) {
        return new BookingRequest(customerId, eventId, quantity, price, CustomerType.NEW, 0, false);
    }

    @BeforeEach
    void setUp() {
        paymentGateway = mock(IPaymentGateway.class);
        notificationService = mock(INotificationService.class);
        eventRepository = mock(IEventRepository.class);
        bookingManager = new BookingManager(paymentGateway, notificationService, eventRepository);
    }

    // ---------------------------------------------------------------- M1-US1

    @Test
    void successfulBooking_chargesTotal_savesBooking_sendsConfirmation_andReturnsTransactionId() {
        BookingRequest request = request(CUSTOMER_ID, EVENT_ID, 3, 2500);
        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);
        when(paymentGateway.processPayment(CUSTOMER_ID, 7125L)).thenReturn(TRANSACTION_ID);

        BookingResult result = bookingManager.processBooking(request);

        assertNotNull(result);
        assertEquals(BookingResult.Status.SUCCESS, result.status());
        assertEquals(TRANSACTION_ID, result.transactionId());

        InOrder inOrder = inOrder(eventRepository, paymentGateway, notificationService);
        inOrder.verify(eventRepository, times(1)).isSoldOut(EVENT_ID);
        inOrder.verify(paymentGateway, times(1)).processPayment(CUSTOMER_ID, 7125L);
        inOrder.verify(eventRepository, times(1))
                .saveBooking(new Booking(CUSTOMER_ID, EVENT_ID, 3, 7125L, TRANSACTION_ID));
        inOrder.verify(notificationService, times(1))
                .sendConfirmation(CUSTOMER_ID, EVENT_ID, TRANSACTION_ID);
        verifyNoMoreInteractions(eventRepository, paymentGateway, notificationService);
    }

    @ParameterizedTest(name = "boundary quantity {0} is accepted")
    @ValueSource(ints = {1, 5})
    void boundaryQuantities_areAccepted_andChargedTheDiscountedTotal(int quantity) {
        long expectedTotal = quantity * 2375L;
        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);
        when(paymentGateway.processPayment(CUSTOMER_ID, expectedTotal)).thenReturn(TRANSACTION_ID);

        BookingResult result = bookingManager.processBooking(
                request(CUSTOMER_ID, EVENT_ID, quantity, 2500));

        assertTrue(result.isSuccess());
        verify(paymentGateway, times(1)).processPayment(CUSTOMER_ID, expectedTotal);
    }

    // ---------------------------------------------------------------- M2 discount

    @Test
    void discountedFinalAmount_isPassedToThePaymentGateway() {
        // 505 cents at 7% (base 5% + newsletter 2%): discount 35.35 is truncated to 35, so 470 is charged.
        BookingRequest request = new BookingRequest(
                CUSTOMER_ID, EVENT_ID, 1, 505, CustomerType.NEW, 0, true);
        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);
        when(paymentGateway.processPayment(CUSTOMER_ID, 470L)).thenReturn(TRANSACTION_ID);

        BookingResult result = bookingManager.processBooking(request);

        assertTrue(result.isSuccess());
        verify(paymentGateway, times(1)).processPayment(CUSTOMER_ID, 470L);
    }

    // ---------------------------------------------------------------- M1-US2

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void invalidRequest_isRejectedBeforeAnyDependencyIsUsed(String description, BookingRequest request) {
        BookingResult result = bookingManager.processBooking(request);

        assertNotNull(result);
        assertEquals(BookingResult.Status.INVALID_REQUEST, result.status());
        assertNull(result.transactionId());
        verifyNoInteractions(eventRepository, paymentGateway, notificationService);
    }

    static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("null request", null),
                Arguments.of("null customerId", request(null, EVENT_ID, 2, 2500)),
                Arguments.of("empty customerId", request("", EVENT_ID, 2, 2500)),
                Arguments.of("blank customerId", request("   ", EVENT_ID, 2, 2500)),
                Arguments.of("null eventId", request(CUSTOMER_ID, null, 2, 2500)),
                Arguments.of("empty eventId", request(CUSTOMER_ID, "", 2, 2500)),
                Arguments.of("blank eventId", request(CUSTOMER_ID, "   ", 2, 2500)),
                Arguments.of("quantity 0 (below minimum)", request(CUSTOMER_ID, EVENT_ID, 0, 2500)),
                Arguments.of("quantity 6 (above maximum)", request(CUSTOMER_ID, EVENT_ID, 6, 2500)),
                Arguments.of("negative quantity", request(CUSTOMER_ID, EVENT_ID, -1, 2500)),
                Arguments.of("price 0", request(CUSTOMER_ID, EVENT_ID, 2, 0)),
                Arguments.of("negative price", request(CUSTOMER_ID, EVENT_ID, 2, -100))
        );
    }

    // ---------------------------------------------------------------- M1-US3

    @Test
    void soldOutEvent_returnsSoldOut_andDoesNotPaySaveOrNotify() {
        BookingRequest request = request(CUSTOMER_ID, EVENT_ID, 2, 2500);
        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(true);

        BookingResult result = bookingManager.processBooking(request);

        assertNotNull(result);
        assertEquals(BookingResult.Status.SOLD_OUT, result.status());
        assertNull(result.transactionId());
        verify(eventRepository, times(1)).isSoldOut(EVENT_ID);
        verify(eventRepository, never()).saveBooking(any());
        verifyNoInteractions(paymentGateway, notificationService);
    }

    // ---------------------------------------------------------------- M1-US4

    @Test
    void failedPayment_returnsPaymentFailed_andDoesNotSaveOrNotify() {
        BookingRequest request = request(CUSTOMER_ID, EVENT_ID, 2, 2500);
        when(eventRepository.isSoldOut(EVENT_ID)).thenReturn(false);
        when(paymentGateway.processPayment(CUSTOMER_ID, 4750L))
                .thenThrow(new PaymentFailedException("card declined"));

        BookingResult result = bookingManager.processBooking(request);

        assertNotNull(result);
        assertEquals(BookingResult.Status.PAYMENT_FAILED, result.status());
        assertNull(result.transactionId());
        verify(eventRepository, times(1)).isSoldOut(EVENT_ID);
        verify(paymentGateway, times(1)).processPayment(CUSTOMER_ID, 4750L);
        verify(eventRepository, never()).saveBooking(any());
        verifyNoInteractions(notificationService);
    }

    // ---------------------------------------------------------------- constructor injection

    @Test
    void constructor_rejectsNullDependencies() {
        assertThrows(NullPointerException.class,
                () -> new BookingManager(null, notificationService, eventRepository));
        assertThrows(NullPointerException.class,
                () -> new BookingManager(paymentGateway, null, eventRepository));
        assertThrows(NullPointerException.class,
                () -> new BookingManager(paymentGateway, notificationService, null));
    }
}
