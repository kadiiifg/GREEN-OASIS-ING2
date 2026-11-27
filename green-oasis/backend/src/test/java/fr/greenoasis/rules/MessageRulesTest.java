package fr.greenoasis.rules;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class MessageRulesTest {

    @Test
    void refuseUnMessageNull() {
        assertThatThrownBy(() -> MessageRules.validateAndNormalize(null))
                .isInstanceOf(InvalidMessageException.class)
                .hasMessage("Le message ne peut pas être vide.");
    }

    @Test
    void refuseUnMessageVide() {
        assertThatThrownBy(() -> MessageRules.validateAndNormalize("   "))
                .isInstanceOf(InvalidMessageException.class);
    }

    @Test
    void supprimeLesEspacesAutour() {
        assertThat(MessageRules.validateAndNormalize("  Bonjour  ")).isEqualTo("Bonjour");
    }

    @Test
    void accepteUnMessageDeLongueurMaximale() {
        String max = "a".repeat(MessageRules.MAX_LENGTH);
        assertThat(MessageRules.validateAndNormalize(max)).hasSize(MessageRules.MAX_LENGTH);
    }

    @Test
    void refuseUnMessageTropLong() {
        String tooLong = "a".repeat(MessageRules.MAX_LENGTH + 1);
        assertThatThrownBy(() -> MessageRules.validateAndNormalize(tooLong))
                .isInstanceOf(InvalidMessageException.class)
                .hasMessageContaining("280");
    }
}
