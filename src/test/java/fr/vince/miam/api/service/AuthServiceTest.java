package fr.vince.miam.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import fr.vince.miam.api.dto.InscriptionRequest;
import fr.vince.miam.api.exception.CodeInvitationInvalideException;
import fr.vince.miam.api.exception.EmailDejaUtiliseException;
import fr.vince.miam.api.model.Foyer;
import fr.vince.miam.api.model.Utilisateur;
import fr.vince.miam.api.repository.FoyerRepository;
import fr.vince.miam.api.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UtilisateurRepository utilisateurs;

    @Mock
    private FoyerRepository foyers;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private LimiteurConnexion limiteur;

    @InjectMocks
    private AuthService service;

    @Test
    void inscrire_enregistreLeMotDePasseChiffre() {
        InscriptionRequest demande = new InscriptionRequest(" Vince@Test.fr ", "motdepasse123", "Notre foyer", null);
        when(passwordEncoder.encode("motdepasse123")).thenReturn("empreinte-chiffree");
        when(foyers.save(any(Foyer.class))).thenAnswer(appel -> appel.getArgument(0));

        service.inscrire(demande);

        ArgumentCaptor<Utilisateur> captureur = ArgumentCaptor.forClass(Utilisateur.class);
        verify(utilisateurs).save(captureur.capture());
        Utilisateur enregistre = captureur.getValue();

        assertThat(enregistre.getMotDePasse()).isEqualTo("empreinte-chiffree");
        assertThat(enregistre.getEmail()).isEqualTo("vince@test.fr");
    }

    @Test
    void inscrire_refuseUnEmailDejaUtilise() {
        InscriptionRequest demande = new InscriptionRequest("vince@test.fr", "motdepasse123", "Notre foyer", null);
        when(utilisateurs.existsByEmail("vince@test.fr")).thenReturn(true);

        assertThatThrownBy(() -> service.inscrire(demande))
                .isInstanceOf(EmailDejaUtiliseException.class);

        verify(foyers, never()).save(any());
        verify(utilisateurs, never()).save(any());
    }

    @Test
    void inscrire_rejointLeFoyerAvecUnCodeValide() {
        Foyer foyerExistant = new Foyer();
        foyerExistant.setNom("Vincent et Mathilde");
        foyerExistant.setCodeInvitation("K7MX2QPA");
        foyerExistant.setCodeInvitationExpireLe(Instant.now().plus(Duration.ofHours(1)));
        when(foyers.findByCodeInvitation("K7MX2QPA")).thenReturn(Optional.of(foyerExistant));

        service.inscrire(new InscriptionRequest("mathilde@test.fr", "courses du samedi", null, "k7mx2qpa"));

        ArgumentCaptor<Utilisateur> captureur = ArgumentCaptor.forClass(Utilisateur.class);
        verify(utilisateurs).save(captureur.capture());
        assertThat(captureur.getValue().getFoyer()).isSameAs(foyerExistant);
        assertThat(foyerExistant.getCodeInvitation()).isNull();
        verify(foyers, never()).save(any());
    }

    @Test
    void inscrire_refuseUnCodeExpire() {
        Foyer foyerExistant = new Foyer();
        foyerExistant.setNom("Vincent et Mathilde");
        foyerExistant.setCodeInvitation("K7MX2QPA");
        foyerExistant.setCodeInvitationExpireLe(Instant.now().minus(Duration.ofHours(1)));
        when(foyers.findByCodeInvitation("K7MX2QPA")).thenReturn(Optional.of(foyerExistant));

        assertThatThrownBy(() -> service.inscrire(
                new InscriptionRequest("mathilde@test.fr", "courses du samedi", null, "K7MX2QPA")))
                .isInstanceOf(CodeInvitationInvalideException.class);

        verify(utilisateurs, never()).save(any());
    }
}