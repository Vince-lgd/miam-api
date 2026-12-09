package fr.vince.miam.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import fr.vince.miam.api.dto.ArticleRequest;
import fr.vince.miam.api.dto.ArticleResponse;
import fr.vince.miam.api.exception.ArticleIntrouvableException;
import fr.vince.miam.api.model.Article;
import fr.vince.miam.api.model.Categorie;
import fr.vince.miam.api.model.Foyer;
import fr.vince.miam.api.model.Utilisateur;
import fr.vince.miam.api.repository.ArticleRepository;
import fr.vince.miam.api.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    private static final String EMAIL = "vince@test.fr";

    @Mock
    private ArticleRepository repository;

    @Mock
    private UtilisateurRepository utilisateurs;

    @InjectMocks
    private ArticleService service;

    private Foyer monFoyer;

    @BeforeEach
    void preparer() {
        monFoyer = new Foyer();
        monFoyer.setNom("Vincent et Mathilde");
        ReflectionTestUtils.setField(monFoyer, "id", UUID.randomUUID());

        Utilisateur moi = new Utilisateur();
        moi.setEmail(EMAIL);
        moi.setFoyer(monFoyer);
        when(utilisateurs.findByEmail(EMAIL)).thenReturn(Optional.of(moi));
    }

    private ArticleRequest demande() {
        return new ArticleRequest("Lait d'avoine", 2, true, Categorie.ALIMENTATION);
    }

    // ---------- Cloisonnement par foyer (anti-IDOR) ----------

    @Test
    void lister_neRenvoieQueLesArticlesDuFoyerDeLUtilisateur() {
        Article lait = new Article();
        lait.setNom("Lait");
        when(repository.findByFoyerIdOrderByNomAsc(monFoyer.getId())).thenReturn(List.of(lait));

        List<ArticleResponse> resultat = service.lister(EMAIL);

        assertThat(resultat).hasSize(1);
        verify(repository, never()).findAll();
    }

    @Test
    void ajouter_rattacheLArticleAuFoyerDeLUtilisateur() {
        when(repository.save(any(Article.class))).thenAnswer(appel -> appel.getArgument(0));

        service.ajouter(EMAIL, demande());

        ArgumentCaptor<Article> captureur = ArgumentCaptor.forClass(Article.class);
        verify(repository).save(captureur.capture());
        assertThat(captureur.getValue().getFoyer()).isSameAs(monFoyer);
    }

    @Test
    void modifier_refuseUnArticleDUnAutreFoyer() {
        UUID idArticleDUnAutreFoyer = UUID.randomUUID();
        when(repository.findByIdAndFoyerId(idArticleDUnAutreFoyer, monFoyer.getId()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.modifier(EMAIL, idArticleDUnAutreFoyer, demande()))
                .isInstanceOf(ArticleIntrouvableException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void supprimer_refuseUnArticleDUnAutreFoyer() {
        UUID idArticleDUnAutreFoyer = UUID.randomUUID();
        when(repository.findByIdAndFoyerId(idArticleDUnAutreFoyer, monFoyer.getId()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.supprimer(EMAIL, idArticleDUnAutreFoyer))
                .isInstanceOf(ArticleIntrouvableException.class);

        verify(repository, never()).delete(any());
    }

    // ---------- Cas nominaux ----------

    @Test
    void modifier_recopieLesNouvellesValeursEtEnregistre() {
        UUID id = UUID.randomUUID();
        Article existant = new Article();
        existant.setNom("Lait");
        when(repository.findByIdAndFoyerId(id, monFoyer.getId())).thenReturn(Optional.of(existant));
        when(repository.save(any(Article.class))).thenAnswer(appel -> appel.getArgument(0));

        ArticleResponse resultat = service.modifier(EMAIL, id, demande());

        assertThat(resultat.nom()).isEqualTo("Lait d'avoine");
        assertThat(resultat.quantite()).isEqualTo(2);
        assertThat(resultat.achete()).isTrue();
        assertThat(resultat.categorie()).isEqualTo(Categorie.ALIMENTATION);
        verify(repository).save(existant);
    }

    @Test
    void supprimer_supprimeLArticleDuFoyer() {
        UUID id = UUID.randomUUID();
        Article existant = new Article();
        when(repository.findByIdAndFoyerId(id, monFoyer.getId())).thenReturn(Optional.of(existant));

        service.supprimer(EMAIL, id);

        verify(repository).delete(existant);
    }
}