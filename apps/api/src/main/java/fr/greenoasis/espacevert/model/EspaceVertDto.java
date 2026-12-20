package fr.greenoasis.espacevert.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Les noms JSON restent ceux du prototype Node, dont dépend encore le frontend. */
public record EspaceVertDto(
        long id,
        @JsonProperty("name") String nom,
        @JsonProperty("city") String ville,
        @JsonProperty("area") long surface,
        @JsonProperty("trees") int arbres) {
}
