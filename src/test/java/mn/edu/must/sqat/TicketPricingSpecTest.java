package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Спецификациас гаргасан EP/BVA тестүүд.
 *
 * <p>T дугаарууд нь test-design.md-ийн тестийн төлөвлөгөөтэй таарна.</p>
 */
class TicketPricingSpecTest {

    private final TicketPricing tp = new TicketPricing();

    @ParameterizedTest(name = "{0}: basePrice({1}) = {2}")
    @DisplayName("basePrice: насны ангиудын зааг утгууд")
    @CsvSource({
        "T2,  0,   0",
        "T4,  5,   0",
        "T5,  6,   5000",
        "T7,  17,  5000",
        "T8,  18,  10000",
        "T10, 64,  10000",
        "T11, 65,  4000",
        "T13, 120, 4000"
    })
    void basePriceAtBoundaries(String id, int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    /** T14, T15, T16. */
    @ParameterizedTest(name = "basePrice({0}) exception")
    @DisplayName("basePrice: 0-120-оос гадуурх нас exception")
    @ValueSource(ints = {121, Integer.MIN_VALUE, Integer.MAX_VALUE})
    void basePriceRejectsInvalidAge(int age) {
        IllegalArgumentException e =
            assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
        assertTrue(e.getMessage().contains("нас"), e.getMessage());
    }

    @ParameterizedTest(name = "{0}: finalPrice({1}, true, 1) = {2}")
    @DisplayName("finalPrice: амралтын өдөр суурь үнэ дээр яг 20% нэмэгдэнэ")
    @CsvSource({
        "T17, 3,  0",
        "T18, 12, 6000",
        "T19, 30, 12000",
        "T20, 70, 4800"
    })
    void weekendAddsTwentyPercent(String id, int age, int expected) {
        assertEquals(expected, tp.finalPrice(age, true, 1));
    }

    @ParameterizedTest(name = "{0}: finalPrice({1}, false, {2}) = {3}")
    @DisplayName("finalPrice: энгийн өдөр хөнгөлөлт 10 хүнээс эхэлнэ")
    @CsvSource({
        "T23, 30, 1,  10000",
        "T24, 30, 9,  10000",
        "T26, 30, 25, 8500",
        "T27, 12, 10, 4250",
        "T28, 70, 10, 3400"
    })
    void weekdayGroupPrice(String id, int age, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, false, groupSize));
    }

    @ParameterizedTest(name = "{0}: finalPrice({1}, true, {2}) = {3}")
    @DisplayName("finalPrice: амралтын өдрийн нэмэгдэл ба бүлгийн хөнгөлөлт хамт")
    @CsvSource({
        "T29, 30, 9,  12000",
        "T30, 30, 10, 10200",
        "T31, 12, 10, 5100",
        "T32, 70, 10, 4080"
    })
    void weekendGroupPrice(String id, int age, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, true, groupSize));
    }

    @ParameterizedTest(name = "{0}: finalPrice({1}, {2}, {3}) exception")
    @DisplayName("finalPrice: хүчингүй бүлэг эсвэл нас exception")
    @CsvSource({
        "T22, 30,  false, -5, groupSize",
        "T33, -1,  false, 1,  нас",
        "T34, 121, true,  10, нас"
    })
    void finalPriceRejectsInvalidInput(String id, int age, boolean weekend, int groupSize, String cause) {
        // Хоёр шалгалт ижил төрлийн exception шиддэг тул аль нь ажилласныг мессежээр ялгана.
        IllegalArgumentException e =
            assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, weekend, groupSize));
        assertTrue(e.getMessage().contains(cause), e.getMessage());
    }
}
