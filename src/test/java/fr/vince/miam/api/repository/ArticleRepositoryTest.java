package fr.vince.miam.api.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import fr.vince.miam.api.model.Article;
import fr.vince.miam.api.model.Foyer;

@DataJpaTest
class ArticleRepositoryTest {

    @Autowired
    private ArticleRepository articles;

    @Autowired
    private FoyerRepository foyers;

    private Foyer foyer(String nom) {
        Foyer foyer = new Foyer();
        foyer.setNom(nom);
        return foyers.save(foyer);
    }

    private Article article(String nom, Foyer foyer) {
        Article article = new Article();
        article.setNom(nom);
        article.setFoyer(foyer);
        return articles.save(article);
    }

    @Test
    void findByIdAndFoyerId_neTrouvePasLArticleDUnAutreFoyer() {
        Foyer nous = foyer("Vincent et Mathilde");
        Foyer voisins = foyer("Les voisins");
        Article painDesVoisins = article("Pain", voisins);

        assertThat(articles.findByIdAndFoyerId(painDesVoisins.getId(), nous.getId())).isEmpty();
        assertThat(articles.findByIdAndFoyerId(painDesVoisins.getId(), voisins.getId())).isPresent();
    }

    @Test
    void findByFoyerId_neRenvoieQueLesArticlesDuFoyer() {
        Foyer nous = foyer("Vincent et Mathilde");
        Foyer voisins = foyer("Les voisins");
        article("Lait", nous);
        article("Œufs", nous);
        article("Pain", voisins);

        List<Article> resultat = articles.findByFoyerIdOrderByNomAsc(nous.getId());

        assertThat(resultat)
                .extracting(Article::getNom)
                .containsExactly("Lait", "Œufs");
    }
}