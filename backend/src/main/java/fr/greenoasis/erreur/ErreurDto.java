package fr.greenoasis.erreur;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ErreurDto(@JsonProperty("error") String message) {
}
