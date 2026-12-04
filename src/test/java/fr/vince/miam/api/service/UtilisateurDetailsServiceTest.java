package fr.vince.miam.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import fr.vince.miam.api.model.Utilisateur;
import fr.vince.miam.api.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class UtilisateurDetailsServiceTest {

    @Mock
    private UtilisateurRepository utilisateurs;

    @InjectMocks
    private UtilisateurDetailsService service;

    @Test
    void chargeLUtilisateurAvecUnEmailNormalise() {
        // 1. Préparer : un utilisateur tel qu'il est enregistré en base
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail("vince@test.fr");
        utilisateur.setMotDePasse("empreinte");

        // 2. Programmer le mock : la base trouve cet utilisateur
        when(utilisateurs.findByEmail("vince@test.fr")).thenReturn(Optional.of(utilisateur));

        // 3. Agir : on cherche avec un e-mail mal saisi (espaces, majuscules)
        UserDetails resultat = service.loadUserByUsername(" Vince@Test.fr ");

        // 4. Vérifier
        assertThat(resultat.getUsername()).isEqualTo("vince@test.fr");
        assertThat(resultat.getPassword()).isEqualTo("empreinte");
    }

    @Test
    void refuseUnEmailInconnu() {
        // 1. Programmer le mock : la base ne trouve personne
        when(utilisateurs.findByEmail("inconnu@test.fr")).thenReturn(Optional.empty());

        // 2. Agir et vérifier : la méthode doit lever une exception
        assertThatThrownBy(() -> service.loadUserByUsername("inconnu@test.fr"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}