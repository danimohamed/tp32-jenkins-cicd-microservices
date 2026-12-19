package ma.emsi.tp32.car;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CarModelTest {

    @Test
    void exposesConstructorValues() {
        Car car = new Car("Dacia", "Logan", new BigDecimal("95000"));

        assertNull(car.getId());
        assertEquals("Dacia", car.getBrand());
        assertEquals("Logan", car.getModel());
        assertEquals(new BigDecimal("95000"), car.getPrice());
    }
}
