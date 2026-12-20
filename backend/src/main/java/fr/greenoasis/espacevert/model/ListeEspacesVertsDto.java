package fr.greenoasis.espacevert.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record ListeEspacesVertsDto(
        @JsonProperty("totals") TotauxDto totaux,
        @JsonProperty("items") List<EspaceVertDto> espacesVerts) {
}
