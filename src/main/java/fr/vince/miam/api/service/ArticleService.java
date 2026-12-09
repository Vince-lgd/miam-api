package fr.vince.miam.api.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.vince.miam.api.dto.ArticleRequest;
import fr.vince.miam.api.dto.ArticleResponse;
import fr.vince.miam.api.exception.ArticleIntrouvableException;
import fr.vince.miam.api.model.Article;
import fr.vince.miam.api.model.Foyer;
import fr.vince.miam.api.model.Utilisateur;
import fr.vince.miam.api.repository.ArticleRepository;
import fr.vince.miam.api.repository.UtilisateurRepository;

@Service
public class ArticleService {

    private final ArticleRepository articles;
    private final UtilisateurRepository utilisateurs;

    public ArticleService(ArticleRepository articles, UtilisateurRepository utilisateurs) {
        this.articles = articles;
        this.utilisateurs = utilisateurs;
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> lister(String email) {
        return articles.findByFoyerIdOrderByNomAsc(foyerDe(email).getId()).stream()
                .map(ArticleResponse::depuis)
                .toList();
    }

    @Transactional
    public ArticleResponse ajouter(String email, ArticleRequest demande) {
        Article article = new Article();
        article.setFoyer(foyerDe(email));
        appliquer(article, demande);
        return ArticleResponse.depuis(articles.save(article));
    }

    @Transactional
    public ArticleResponse modifier(String email, UUID id, ArticleRequest modifications) {
        Article article = trouver(email, id);
        appliquer(article, modifications);
        return ArticleResponse.depuis(articles.save(article));
    }

    @Transactional
    public void supprimer(String email, UUID id) {
        articles.delete(trouver(email, id));
    }

    private Article trouver(String email, UUID id) {
        return articles.findByIdAndFoyerId(id, foyerDe(email).getId())
                .orElseThrow(() -> new ArticleIntrouvableException(id));
    }

    private Foyer foyerDe(String email) {
        return utilisateurs.findByEmail(email)
                .map(Utilisateur::getFoyer)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
    }

    private void appliquer(Article article, ArticleRequest demande) {
        article.setNom(demande.nom().trim());
        article.setQuantite(demande.quantite());
        article.setAchete(demande.achete());
        article.setCategorie(demande.categorie());
    }
}