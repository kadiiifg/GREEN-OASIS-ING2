package fr.greenoasis.espacevert.repository;

import fr.greenoasis.espacevert.model.EspaceVertDto;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * Jeu de données du prototype, en mémoire. « Espace vert » n'est pas un terme du
 * lexique : ce package disparaît quand les jardins et les parcelles arrivent en base.
 */
@Repository
public class EspaceVertRepository {

    private static final List<EspaceVertDto> ESPACES_VERTS = List.of(
            new EspaceVertDto(1, "Square Dufour", "Créteil", 4200, 68),
            new EspaceVertDto(2, "Parc des Coteaux", "Créteil", 31500, 540),
            new EspaceVertDto(3, "Jardin de la Lévrière", "Maisons-Alfort", 7800, 123));

    public List<EspaceVertDto> lister() {
        return ESPACES_VERTS;
    }

    public Optional<EspaceVertDto> trouver(long id) {
        return ESPACES_VERTS.stream().filter(espaceVert -> espaceVert.id() == id).findFirst();
    }
}
