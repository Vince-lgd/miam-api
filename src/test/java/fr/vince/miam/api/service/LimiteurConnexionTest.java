package fr.vince.miam.api.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import fr.vince.miam.api.exception.TropDeTentativesException;

class LimiteurConnexionTest {

    private final LimiteurConnexion limiteur = new LimiteurConnexion();
    private final String email = "vince@test.fr";

    @Test
    void bloqueApresCinqEchecs() {
        for (int i = 0; i < 5; i++) {
            limiteur.enregistrerEchec(email);
        }

        assertThatThrownBy(() -> limiteur.verifier(email))
                .isInstanceOf(TropDeTentativesException.class);
    }

    @Test
    void neBloquePasAvantCinqEchecs() {
        for (int i = 0; i < 4; i++) {
            limiteur.enregistrerEchec(email);
        }

        assertThatCode(() -> limiteur.verifier(email))
                .doesNotThrowAnyException();
    }

    @Test
    void uneConnexionReussieRemetLeCompteurAZero() {
        for (int i = 0; i < 5; i++) {
            limiteur.enregistrerEchec(email);
        }
        limiteur.reinitialiser(email);

        assertThatCode(() -> limiteur.verifier(email))
                .doesNotThrowAnyException();
    }
}