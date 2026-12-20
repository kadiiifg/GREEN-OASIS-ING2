package fr.greenoasis.erreur;

import fr.greenoasis.espacevert.service.EspaceVertIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Traduit les exceptions métier en réponses HTTP, pour toute l'API. */
@RestControllerAdvice
public class GestionnaireErreurs {

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErreurDto traiterIntrouvable(EspaceVertIntrouvableException exception) {
        return new ErreurDto(exception.getMessage());
    }
}
