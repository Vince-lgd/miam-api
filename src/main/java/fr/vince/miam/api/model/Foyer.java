package fr.vince.miam.api.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Foyer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    private String nom;

    @Column(unique = true, length = 8)
    private String codeInvitation;

    private Instant codeInvitationExpireLe;

    public UUID getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCodeInvitation() {
        return codeInvitation;
    }

    public void setCodeInvitation(String codeInvitation) {
        this.codeInvitation = codeInvitation;
    }

    public Instant getCodeInvitationExpireLe() {
        return codeInvitationExpireLe;
    }

    public void setCodeInvitationExpireLe(Instant codeInvitationExpireLe) {
        this.codeInvitationExpireLe = codeInvitationExpireLe;
    }
}