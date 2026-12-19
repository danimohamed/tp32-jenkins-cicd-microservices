package ma.emsi.tp32.car;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedCars(CarRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new Car("Dacia", "Logan", new BigDecimal("95000")),
                        new Car("Renault", "Clio", new BigDecimal("135000")),
                        new Car("Renault", "BYD", new BigDecimal("1350000")),
                        new Car("Renault", "BYED", new BigDecimal("350000")),
                        new Car("RenSault", "BSYD", new BigDecimal("10000")),
                        new Car("Peugeot", "208", new BigDecimal("159000"))
                ));
            }
        };
    }
}
