package fr.vince.miam.api.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.vince.miam.api.dto.InvitationResponse;
import fr.vince.miam.api.model.Foyer;
import fr.vince.miam.api.model.Utilisateur;
import fr.vince.miam.api.repository.UtilisateurRepository;

@Service
public class FoyerService {

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LONGUEUR = 8;
    private static final Duration VALIDITE = Duration.ofHours(48);

    private final SecureRandom aleatoire = new SecureRandom();
    private final UtilisateurRepository utilisateurs;

    public FoyerService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Transactional
    public InvitationResponse genererInvitation(String email) {
        Foyer foyer = utilisateurs.findByEmail(email)
                .map(Utilisateur::getFoyer)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));

        String code = genererCode();
        Instant expiration = Instant.now().plus(VALIDITE);
        foyer.setCodeInvitation(code);
        foyer.setCodeInvitationExpireLe(expiration);

        return new InvitationResponse(code, expiration);
    }

    private String genererCode() {
        StringBuilder code = new StringBuilder(LONGUEUR);
        for (int i = 0; i < LONGUEUR; i++) {
            code.append(ALPHABET.charAt(aleatoire.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }
}