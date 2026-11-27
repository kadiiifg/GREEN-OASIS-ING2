package fr.greenoasis.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateMessageRequest(
        @NotBlank(message = "Le message ne peut pas être vide.")
        @Size(max = 280, message = "Le message dépasse 280 caractères.")
        String content) {
}
