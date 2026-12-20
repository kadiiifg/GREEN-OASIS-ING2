package fr.greenoasis.espacevert.controller;

import fr.greenoasis.erreur.ErreurDto;
import fr.greenoasis.espacevert.model.EspaceVertDto;
import fr.greenoasis.espacevert.model.ListeEspacesVertsDto;
import fr.greenoasis.espacevert.service.EspaceVertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Reprend les routes du prototype Node, au même chemin et au même format. */
@RestController
@RequestMapping("/api/spaces")
public class EspaceVertController {

    private final EspaceVertService espaceVertService;

    public EspaceVertController(EspaceVertService espaceVertService) {
        this.espaceVertService = espaceVertService;
    }

    @Operation(summary = "Lister les espaces verts et leurs totaux")
    @GetMapping
    public ListeEspacesVertsDto lister() {
        return espaceVertService.lister();
    }

    @Operation(summary = "Lire un espace vert")
    @ApiResponse(responseCode = "200", description = "Espace vert trouvé")
    @ApiResponse(responseCode = "404", description = "Espace vert introuvable",
            content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    @GetMapping("/{id}")
    public EspaceVertDto trouver(@PathVariable long id) {
        return espaceVertService.trouver(id);
    }
}
