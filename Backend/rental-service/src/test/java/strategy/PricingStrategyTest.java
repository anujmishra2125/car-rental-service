package strategy;

import com.carrental.strategy.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingStrategyTest {

    @Test
    void testSedanPricing() {
        PricingStrategy strategy = new SedanPricingStrategy();

        assertPrice(100, strategy.calculatePrice(5, 40, 2));
        assertPrice(180, strategy.calculatePrice(9, 40, 2));
        assertPrice(150, strategy.calculatePrice(10, 40, 2));
    }

    @Test
    void testSuvPricing() {
        PricingStrategy strategy = new SuvPricingStrategy();

        assertPrice(175, strategy.calculatePrice(5, 40, 2));
        assertPrice(75, strategy.calculatePrice(5, 0, 2));
    }

    @Test
    void testVanPricing() {
        PricingStrategy strategy = new VanPricingStrategy();

        assertPrice(121, strategy.calculatePrice(5, 40, 2));
    }

    @Test
    void testPickupTruckPricing() {
        PricingStrategy strategy = new PickupTruckPricingStrategy();

        assertPrice(165, strategy.calculatePrice(5, 40, 2));
        assertPrice(150, strategy.calculatePrice(5, 40, 3));
    }

    private void assertPrice(double expected, BigDecimal actual) {
        assertEquals(0, BigDecimal.valueOf(expected).compareTo(actual));
    }
}