package fr.vince.miam.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.vince.miam.api.dto.ConnexionRequest;
import fr.vince.miam.api.dto.InscriptionRequest;
import fr.vince.miam.api.dto.UtilisateurResponse;
import fr.vince.miam.api.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService service;
    private final SecurityContextRepository contextes = new HttpSessionSecurityContextRepository();

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponse inscrire(@Valid @RequestBody InscriptionRequest demande) {
        return service.inscrire(demande);
    }

    @GetMapping("/csrf")
    public void csrf(CsrfToken jeton) {
        jeton.getToken();
    }

    @GetMapping("/moi")
    public UtilisateurResponse moi(Authentication authentification) {
        return service.utilisateurConnecte(authentification.getName());
    }

    @PostMapping("/connexion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void connexion(@Valid @RequestBody ConnexionRequest demande,
            HttpServletRequest requete, HttpServletResponse reponse) {
        Authentication authentification = service.connecter(demande);

        if (requete.getSession(false) != null) {
            requete.changeSessionId();
        }

        SecurityContext contexte = SecurityContextHolder.createEmptyContext();
        contexte.setAuthentication(authentification);
        SecurityContextHolder.setContext(contexte);
        contextes.saveContext(contexte, requete, reponse);
    }
}