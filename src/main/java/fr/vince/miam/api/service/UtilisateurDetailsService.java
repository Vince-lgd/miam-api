package fr.vince.miam.api.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import fr.vince.miam.api.model.Utilisateur;
import fr.vince.miam.api.repository.UtilisateurRepository;

@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurs;

    public UtilisateurDetailsService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String emailNormalise = email.trim().toLowerCase();

        Utilisateur utilisateur = utilisateurs.findByEmail(emailNormalise)
                .orElseThrow(() -> new UsernameNotFoundException("Identifiants incorrects"));

        return User.withUsername(utilisateur.getEmail())
                .password(utilisateur.getMotDePasse())
                .roles("UTILISATEUR")
                .build();
    }
}