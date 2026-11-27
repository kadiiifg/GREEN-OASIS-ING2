package fr.greenoasis.rules;

/**
 * Règles métier des messages, en fonctions pures (pas de Spring, pas de base).
 * Les mêmes règles existent côté front (frontend/src/rules/messageRules.ts).
 */
public final class MessageRules {

    public static final int MAX_LENGTH = 280;

    private MessageRules() {
    }

    /**
     * Valide et normalise le contenu d'un message.
     *
     * @return le contenu sans espaces autour
     * @throws InvalidMessageException si le message est vide ou trop long
     */
    public static String validateAndNormalize(String content) {
        if (content == null || content.isBlank()) {
            throw new InvalidMessageException("Le message ne peut pas être vide.");
        }
        String trimmed = content.strip();
        if (trimmed.length() > MAX_LENGTH) {
            throw new InvalidMessageException("Le message dépasse " + MAX_LENGTH + " caractères.");
        }
        return trimmed;
    }
}
