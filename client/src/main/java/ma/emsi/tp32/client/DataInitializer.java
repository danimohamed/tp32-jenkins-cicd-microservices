package ma.emsi.tp32.client;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedClients(ClientRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new Client("Mohamed", "Dani", "mohameddani993@gmail.com"),
                        new Client("Jamal", "isl", "mohameddani993@gmail.com"),
                        new Client("Jdamal", "idsl", "mohameddandi993@gmail.com"),
                        new Client("Jdamal", "idssl", "mohameddasndi993@gmail.com"),
                        new Client("Amina", "El Amrani", "amina@emsi.ma")
                ));
            }
        };
    }
}
