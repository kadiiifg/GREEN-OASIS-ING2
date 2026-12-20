package fr.greenoasis.espacevert.service;

import fr.greenoasis.espacevert.model.EspaceVertDto;
import fr.greenoasis.espacevert.model.ListeEspacesVertsDto;
import fr.greenoasis.espacevert.model.TotauxDto;
import fr.greenoasis.espacevert.repository.EspaceVertRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EspaceVertService {

    private final EspaceVertRepository espaceVertRepository;

    public EspaceVertService(EspaceVertRepository espaceVertRepository) {
        this.espaceVertRepository = espaceVertRepository;
    }

    public ListeEspacesVertsDto lister() {
        List<EspaceVertDto> espacesVerts = espaceVertRepository.lister();
        TotauxDto totaux = new TotauxDto(
                espacesVerts.size(),
                espacesVerts.stream().mapToLong(EspaceVertDto::surface).sum(),
                espacesVerts.stream().mapToInt(EspaceVertDto::arbres).sum());
        return new ListeEspacesVertsDto(totaux, espacesVerts);
    }

    public EspaceVertDto trouver(long id) {
        return espaceVertRepository.trouver(id)
                .orElseThrow(() -> new EspaceVertIntrouvableException(id));
    }
}
