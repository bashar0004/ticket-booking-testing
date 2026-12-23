package edu.course.booking;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests for {@link DiscountCalculator}, designed with Input Space Partitioning (ISP).
 *
 * <p>Characteristics and blocks:
 * <ul>
 *   <li>customer type: NEW, REGULAR, PREMIUM</li>
 *   <li>order count: below 0 (invalid), 0-9, 10 or more</li>
 *   <li>newsletter: subscribed, not subscribed</li>
 * </ul>
 * NEW with 10 or more orders is infeasible. The valid blocks are covered by the pair-wise table below.
 */
class DiscountCalculatorTest {

    private final DiscountCalculator calculator = new DiscountCalculator();

    // Representative values: 5 stands for the block "0-9 orders", 12 for the block "10 or more orders".
    // Pair-wise table: all 15 feasible pairs of blocks are covered by these 6 rows.
    //   row | type    | orders block | newsletter | expected discount
    //    1  | NEW     | 0-9          | yes        | 5 + 2 + 0 = 7
    //    2  | NEW     | 0-9          | no         | 5
    //    3  | REGULAR | 0-9          | yes        | 5 + 2 + 3 = 10
    //    4  | REGULAR | 10+          | no         | 5 + 3 + 5 = 13
    //    5  | PREMIUM | 10+          | yes        | 5 + 2 + 5 + 5 = 17, capped to 15
    //    6  | PREMIUM | 0-9          | no         | 5 + 5 = 10
    @ParameterizedTest(name = "[{index}] {0}, {1} orders, newsletter={2} -> {3}%")
    @CsvSource({
            "NEW,     5,  true,  7",
            "NEW,     5,  false, 5",
            "REGULAR, 5,  true,  10",
            "REGULAR, 12, false, 13",
            "PREMIUM, 12, true,  15",
            "PREMIUM, 5,  false, 10"
    })
    void pairwiseRows_returnTheExpectedDiscountPercent(CustomerType type, int orders,
                                                       boolean newsletter, int expectedPercent) {
        assertEquals(expectedPercent, calculator.calculateDiscountPercent(type, orders, newsletter));
    }
}
