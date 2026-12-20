package fr.greenoasis.espacevert.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

/** Fige le format JSON attendu par le frontend, identique à celui du prototype Node. */
@SpringBootTest
@AutoConfigureMockMvc
class EspaceVertControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void renvoieLaListeAuFormatDuPrototype() throws Exception {
        mockMvc.perform(get("/api/spaces"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                          "totals": {"count": 3, "area": 43500, "trees": 731},
                          "items": [
                            {"id": 1, "name": "Square Dufour", "city": "Créteil", "area": 4200, "trees": 68},
                            {"id": 2, "name": "Parc des Coteaux", "city": "Créteil", "area": 31500, "trees": 540},
                            {"id": 3, "name": "Jardin de la Lévrière", "city": "Maisons-Alfort", "area": 7800, "trees": 123}
                          ]
                        }""", JsonCompareMode.STRICT));
    }

    @Test
    void renvoieUnEspaceVert() throws Exception {
        mockMvc.perform(get("/api/spaces/1"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"id": 1, "name": "Square Dufour", "city": "Créteil", "area": 4200, "trees": 68}""",
                        JsonCompareMode.STRICT));
    }

    @Test
    void renvoie404SiAbsent() throws Exception {
        mockMvc.perform(get("/api/spaces/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().json("""
                        {"error": "Espace vert introuvable : 99"}""", JsonCompareMode.STRICT));
    }
}
