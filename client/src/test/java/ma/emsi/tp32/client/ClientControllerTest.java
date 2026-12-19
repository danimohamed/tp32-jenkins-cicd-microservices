package ma.emsi.tp32.client;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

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

@WebMvcTest(ClientController.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClientRepository repository;

    @Test
    void findAllReturnsAllClients() throws Exception {
        when(repository.findAll()).thenReturn(List.of(new Client("Mohamed", "Dani", "mohamed@emsi.ma")));

        mockMvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Mohamed"))
                .andExpect(jsonPath("$[0].email").value("mohamed@emsi.ma"));
    }

    @Test
    void findByIdReturnsNotFoundWhenMissing() throws Exception {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/clients/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByIdReturnsClientWhenPresent() throws Exception {
        when(repository.findById(1L)).thenReturn(Optional.of(new Client("Amina", "El Amrani", "amina@emsi.ma")));

        mockMvc.perform(get("/clients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("El Amrani"));
    }

    @Test
    void createRejectsInvalidPayload() throws Exception {
        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"\",\"lastName\":\"\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest());

        verify(repository, never()).save(any(Client.class));
    }

    @Test
    void createRejectsDuplicateEmail() throws Exception {
        when(repository.existsByEmail("mohamed@emsi.ma")).thenReturn(true);

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Mohamed\",\"lastName\":\"Dani\",\"email\":\"mohamed@emsi.ma\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Email already used"));

        verify(repository, never()).save(any(Client.class));
    }

    @Test
    void createPersistsValidClient() throws Exception {
        Client saved = new Client("Jamal", "Isl", "jamal@emsi.ma");
        when(repository.existsByEmail("jamal@emsi.ma")).thenReturn(false);
        when(repository.save(any(Client.class))).thenReturn(saved);

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Jamal\",\"lastName\":\"Isl\",\"email\":\"jamal@emsi.ma\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("jamal@emsi.ma"));
    }

    @Test
    void deleteReturnsNotFoundWhenMissing() throws Exception {
        when(repository.existsById(5L)).thenReturn(false);

        mockMvc.perform(delete("/clients/5"))
                .andExpect(status().isNotFound());

        verify(repository, never()).deleteById(any());
    }

    @Test
    void deleteRemovesExistingClient() throws Exception {
        when(repository.existsById(2L)).thenReturn(true);

        mockMvc.perform(delete("/clients/2"))
                .andExpect(status().isNoContent());
    }
}
