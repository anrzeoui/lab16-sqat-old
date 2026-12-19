package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

/**
 * finalPrice-ийн шинж чанаруудыг санамсаргүй оролтоор шалгах тестүүд (Лаб 13-ын санаа).
 *
 * <p>Seed тогтмол тул ажиллуулалт бүр ижил оролт ашиглана, унасан тохиолдлыг давтаж болно.</p>
 */
class TicketPricingPropertyTest {

    private static final int SAMPLES = 200;

    private final TicketPricing tp = new TicketPricing();

    @RepeatedTest(5)
    @DisplayName("Үнэ сөрөг биш, бүлгийн үнэ ганцаарчилсан үнээс ихгүй, амралтын өдөр хямдрахгүй")
    void priceRelationsHold(RepetitionInfo info) {
        Random random = new Random(info.getCurrentRepetition());
        for (int i = 0; i < SAMPLES; i++) {
            int age = random.nextInt(121);
            boolean weekend = random.nextBoolean();
            int groupSize = 1 + random.nextInt(100);
            int price = tp.finalPrice(age, weekend, groupSize);
            String input = "age=" + age + ", weekend=" + weekend + ", groupSize=" + groupSize;

            assertTrue(price >= 0, input);
            assertTrue(price <= tp.finalPrice(age, weekend, 1), input);
            assertTrue(tp.finalPrice(age, true, groupSize) >= tp.finalPrice(age, false, groupSize), input);
        }
    }

    @RepeatedTest(5)
    @DisplayName("Хөнгөлөлтийн нэг ангийн доторх бүлгийн хэмжээ үнэд нөлөөлөхгүй")
    void priceIsConstantWithinGroupClass(RepetitionInfo info) {
        Random random = new Random(info.getCurrentRepetition());
        for (int i = 0; i < SAMPLES; i++) {
            int age = random.nextInt(121);
            boolean weekend = random.nextBoolean();
            int small = 1 + random.nextInt(9);
            int large = 10 + random.nextInt(1000);

            assertEquals(tp.finalPrice(age, weekend, 1), tp.finalPrice(age, weekend, small),
                "age=" + age + ", groupSize=" + small);
            assertEquals(tp.finalPrice(age, weekend, 10), tp.finalPrice(age, weekend, large),
                "age=" + age + ", groupSize=" + large);
        }
    }
}
