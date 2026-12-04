package fr.vince.miam.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AuthentificationConfig {

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService utilisateurs, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider fournisseur = new DaoAuthenticationProvider(utilisateurs);
        fournisseur.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(fournisseur);
    }
}