package fr.vince.miam.api.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.AuthenticationException;

import fr.vince.miam.api.dto.ConnexionRequest;
import fr.vince.miam.api.dto.InscriptionRequest;
import fr.vince.miam.api.dto.UtilisateurResponse;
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

        Foyer foyer = new Foyer();
        foyer.setNom(demande.nomFoyer().trim());
        foyers.save(foyer);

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
}