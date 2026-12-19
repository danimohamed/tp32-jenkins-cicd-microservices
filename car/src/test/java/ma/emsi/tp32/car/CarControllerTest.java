package ma.emsi.tp32.car;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CarController.class)
class CarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CarRepository repository;

    @Test
    void findAllReturnsAllCars() throws Exception {
        when(repository.findAll()).thenReturn(List.of(new Car("Dacia", "Logan", new BigDecimal("95000"))));

        mockMvc.perform(get("/cars"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].brand").value("Dacia"))
                .andExpect(jsonPath("$[0].model").value("Logan"));
    }

    @Test
    void findByIdReturnsNotFoundWhenMissing() throws Exception {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/cars/42"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByIdReturnsCarWhenPresent() throws Exception {
        Car car = new Car("Renault", "Clio", new BigDecimal("135000"));
        when(repository.findById(1L)).thenReturn(Optional.of(car));

        mockMvc.perform(get("/cars/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand").value("Renault"));
    }

    @Test
    void createRejectsInvalidPayload() throws Exception {
        mockMvc.perform(post("/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"brand\":\"\",\"model\":\"\",\"price\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid car payload"));

        verify(repository, never()).save(any());
    }

    @Test
    void createPersistsValidCar() throws Exception {
        Car saved = new Car("Peugeot", "208", new BigDecimal("159000"));
        when(repository.save(any(Car.class))).thenReturn(saved);

        mockMvc.perform(post("/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"brand\":\"Peugeot\",\"model\":\"208\",\"price\":159000}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.model").value("208"));
    }

    @Test
    void deleteReturnsNotFoundWhenMissing() throws Exception {
        when(repository.existsById(7L)).thenReturn(false);

        mockMvc.perform(delete("/cars/7"))
                .andExpect(status().isNotFound());

        verify(repository, never()).deleteById(any());
    }

    @Test
    void deleteRemovesExistingCar() throws Exception {
        when(repository.existsById(3L)).thenReturn(true);

        mockMvc.perform(delete("/cars/3"))
                .andExpect(status().isNoContent());
    }
}
