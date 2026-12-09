package fr.vince.miam.api.service;

import java.time.Instant;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.vince.miam.api.dto.ConnexionRequest;
import fr.vince.miam.api.dto.InscriptionRequest;
import fr.vince.miam.api.dto.UtilisateurResponse;
import fr.vince.miam.api.exception.CodeInvitationInvalideException;
import fr.vince.miam.api.exception.EmailDejaUtiliseException;
import fr.vince.miam.api.model.Foyer;
import fr.vince.miam.api.model.Utilisateur;
import fr.vince.miam.api.repository.FoyerRepository;
import fr.vince.miam.api.repository.UtilisateurRepository;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurs;
    private final FoyerRepository foyers;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final LimiteurConnexion limiteur;

    public AuthService(UtilisateurRepository utilisateurs, FoyerRepository foyers,
            PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
            LimiteurConnexion limiteur) {
        this.utilisateurs = utilisateurs;
        this.foyers = foyers;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.limiteur = limiteur;
    }

    public Authentication connecter(ConnexionRequest demande) {
        String email = demande.email().trim().toLowerCase();
        limiteur.verifier(email);
        try {
            Authentication authentification = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, demande.motDePasse()));
            limiteur.reinitialiser(email);
            return authentification;
        } catch (AuthenticationException e) {
            limiteur.enregistrerEchec(email);
            throw e;
        }
    }

    @Transactional
    public UtilisateurResponse inscrire(InscriptionRequest demande) {
        String email = demande.email().trim().toLowerCase();
        if (utilisateurs.existsByEmail(email)) {
            throw new EmailDejaUtiliseException(email);
        }

        boolean avecCode = demande.codeInvitation() != null && !demande.codeInvitation().isBlank();
        Foyer foyer = avecCode
                ? rejoindreFoyer(demande.codeInvitation())
                : creerFoyer(demande.nomFoyer());

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(passwordEncoder.encode(demande.motDePasse()));
        utilisateur.setFoyer(foyer);
        utilisateurs.save(utilisateur);

        return UtilisateurResponse.depuis(utilisateur);
    }

    @Transactional(readOnly = true)
    public UtilisateurResponse utilisateurConnecte(String email) {
        return utilisateurs.findByEmail(email)
                .map(UtilisateurResponse::depuis)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
    }

    private Foyer creerFoyer(String nom) {
        Foyer foyer = new Foyer();
        foyer.setNom(nom.trim());
        return foyers.save(foyer);
    }

    private Foyer rejoindreFoyer(String code) {
        Foyer foyer = foyers.findByCodeInvitation(code.trim().toUpperCase())
                .filter(f -> f.getCodeInvitationExpireLe() != null
                        && Instant.now().isBefore(f.getCodeInvitationExpireLe()))
                .orElseThrow(CodeInvitationInvalideException::new);

        foyer.setCodeInvitation(null);
        foyer.setCodeInvitationExpireLe(null);
        return foyer;
    }
}