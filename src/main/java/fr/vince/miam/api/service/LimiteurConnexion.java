package fr.vince.miam.api.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import fr.vince.miam.api.exception.TropDeTentativesException;

@Service
public class LimiteurConnexion {

    private static final int ESSAIS_MAX = 5;
    private static final Duration DUREE = Duration.ofMinutes(15);

    private record Echecs(int nombre, Instant debut) {
    }

    private final Map<String, Echecs> echecs = new ConcurrentHashMap<>();

    public void verifier(String email) {
        Echecs actuels = echecs.get(email);
        if (actuels == null) {
            return;
        }
        if (estExpire(actuels)) {
            echecs.remove(email);
        } else if (actuels.nombre() >= ESSAIS_MAX) {
            throw new TropDeTentativesException();
        }
    }

    public void enregistrerEchec(String email) {
        echecs.merge(email, new Echecs(1, Instant.now()),
                (ancien, nouveau) -> estExpire(ancien) ? nouveau : new Echecs(ancien.nombre() + 1, ancien.debut()));
    }

    public void reinitialiser(String email) {
        echecs.remove(email);
    }

    private boolean estExpire(Echecs e) {
        return Instant.now().isAfter(e.debut().plus(DUREE));
    }
}