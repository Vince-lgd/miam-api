package fr.vince.miam.api.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.vince.miam.api.dto.ArticleRequest;
import fr.vince.miam.api.dto.ArticleResponse;
import fr.vince.miam.api.service.ArticleService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService service;

    public ArticleController(ArticleService service) {
        this.service = service;
    }

    @GetMapping
    public List<ArticleResponse> lister(Authentication authentification) {
        return service.lister(authentification.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponse ajouter(Authentication authentification,
            @Valid @RequestBody ArticleRequest demande) {
        return service.ajouter(authentification.getName(), demande);
    }

    @PutMapping("/{id}")
    public ArticleResponse modifier(Authentication authentification, @PathVariable UUID id,
            @Valid @RequestBody ArticleRequest modifications) {
        return service.modifier(authentification.getName(), id, modifications);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(Authentication authentification, @PathVariable UUID id) {
        service.supprimer(authentification.getName(), id);
    }
}