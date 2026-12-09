package fr.vince.miam.api.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.vince.miam.api.dto.InvitationResponse;
import fr.vince.miam.api.service.FoyerService;

@RestController
@RequestMapping("/foyer")
public class FoyerController {

    private final FoyerService service;

    public FoyerController(FoyerService service) {
        this.service = service;
    }

    @PostMapping("/invitation")
    public InvitationResponse genererInvitation(Authentication authentification) {
        return service.genererInvitation(authentification.getName());
    }
}