package fr.greenoasis.contrat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Écrit openapi.json à chaque build : le contrat versionné suit toujours le code. */
@SpringBootTest
@AutoConfigureMockMvc
class ContratOpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void genereLeContrat() throws Exception {
        String contrat = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8)
                .replace("\r\n", "\n");

        assertThat(contrat).contains("\"/api/health\"", "\"/api/spaces\"", "\"/api/spaces/{id}\"");
        Files.writeString(Path.of("openapi.json"), contrat + "\n");
    }
}
