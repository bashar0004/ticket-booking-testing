# Ticket Booking System

Software Testing (2010031410) semester project: a small ticket booking system used to practise Test-Driven Development, mocking, Input Space Partitioning, pair-wise coverage and parameterized testing.

## What it does

`BookingManager.processBooking(...)` validates a request (1 to 5 tickets), checks that the event is not sold out, applies the customer's discount, charges the final amount, saves the booking and sends a confirmation. Payment, notification and storage are interfaces, replaced by Mockito test doubles in the tests.

## Discount rules (Milestone 2)

| Rule | Discount |
|---|---|
| Base, every valid customer | 5% |
| Newsletter subscriber | +2% |
| Customer type | NEW +0%, REGULAR +3%, PREMIUM +5% |
| 10 or more orders in the last year | +5% |
| Maximum total | 15% |

The amount charged is `subtotal - (subtotal * percent / 100)`, using integer division.

`DiscountCalculator` throws `IllegalArgumentException` for a null customer type, a negative order count, or a NEW customer with 10 or more orders. `BookingManager` lets this exception through, so nothing is charged, saved or sent.

## Tests

- `BookingManagerTest`: booking outcomes, interaction verification and the discounted payment amount.
- `DiscountCalculatorTest`: pair-wise parameterized test, invalid and infeasible inputs, and order-count boundaries.

## Quick start

### Requirements

- Java 17 or later
- Maven 3.9 or later
- Git

Check your installation:

```bash
java -version
mvn -version
git --version
```

Run all tests:

```bash
mvn clean test
```

Generate the optional JaCoCo report:

```bash
mvn clean test jacoco:report
```

The HTML report will be available at `target/site/jacoco/index.html`.

## Where to work

- Production code: `src/main/java/edu/course/booking/`
- Test code: `src/test/java/edu/course/booking/`
- Report and submission templates: `docs/templates/`
- Student guides: `docs/guides/`

You may add small supporting classes and packages when needed. Do not add a GUI, database, REST API, or real external integrations.

## Important

- Do not commit passwords, tokens, private data, or build output.
- All group members must make meaningful commits from their own accounts.
- AI-assisted work must be reviewed, verified, and disclosed as required by the specification.
- The submitted commit hash must match the assessed repository state.
