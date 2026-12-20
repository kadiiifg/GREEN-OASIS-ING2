package fr.greenoasis.espacevert.service;

public class EspaceVertIntrouvableException extends RuntimeException {

    public EspaceVertIntrouvableException(long id) {
        super("Espace vert introuvable : " + id);
    }
}
