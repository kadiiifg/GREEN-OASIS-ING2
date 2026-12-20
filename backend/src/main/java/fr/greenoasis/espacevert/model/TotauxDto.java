package fr.greenoasis.espacevert.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TotauxDto(
        @JsonProperty("count") int nombre,
        @JsonProperty("area") long surface,
        @JsonProperty("trees") int arbres) {
}
