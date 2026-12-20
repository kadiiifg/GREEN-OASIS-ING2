package fr.greenoasis.espacevert.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.greenoasis.espacevert.model.TotauxDto;
import fr.greenoasis.espacevert.repository.EspaceVertRepository;
import org.junit.jupiter.api.Test;

/** Reprend les quatre tests du prototype Node. */
class EspaceVertServiceTest {

    private final EspaceVertService espaceVertService = new EspaceVertService(new EspaceVertRepository());

    @Test
    void listeTousLesEspacesVerts() {
        assertThat(espaceVertService.lister().espacesVerts()).hasSize(3);
    }

    @Test
    void trouveUnEspaceVertParIdentifiant() {
        assertThat(espaceVertService.trouver(2).nom()).isEqualTo("Parc des Coteaux");
    }

    @Test
    void signaleUnEspaceVertAbsent() {
        assertThatThrownBy(() -> espaceVertService.trouver(99))
                .isInstanceOf(EspaceVertIntrouvableException.class)
                .hasMessage("Espace vert introuvable : 99");
    }

    @Test
    void additionneSurfacesEtArbres() {
        assertThat(espaceVertService.lister().totaux()).isEqualTo(new TotauxDto(3, 43500, 731));
    }
}
