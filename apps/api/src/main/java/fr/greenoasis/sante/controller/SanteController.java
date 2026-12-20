package fr.greenoasis.sante.controller;

import fr.greenoasis.sante.model.SanteDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SanteController {

    private final String release;

    public SanteController(@Value("${greenoasis.release}") String release) {
        this.release = release;
    }

    @Operation(summary = "Vérifier que l'API répond, et quelle release tourne")
    @GetMapping("/api/health")
    public SanteDto lireSante() {
        return new SanteDto("ok", release);
    }
}
