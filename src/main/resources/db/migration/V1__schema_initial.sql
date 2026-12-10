CREATE TABLE foyer (
    id                        UUID PRIMARY KEY,
    nom                       VARCHAR(255) NOT NULL,
    code_invitation           VARCHAR(8) UNIQUE,
    code_invitation_expire_le TIMESTAMP(6) WITH TIME ZONE
);

CREATE TABLE utilisateur (
    id           UUID PRIMARY KEY,
    email        VARCHAR(255) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    foyer_id     UUID NOT NULL REFERENCES foyer (id)
);

CREATE TABLE article (
    id        UUID PRIMARY KEY,
    nom       VARCHAR(255) NOT NULL,
    quantite  INTEGER NOT NULL CHECK (quantite >= 1),
    achete    BOOLEAN NOT NULL,
    categorie VARCHAR(255) NOT NULL
        CHECK (categorie IN ('ALIMENTATION', 'ENTRETIEN', 'HYGIENE', 'AUTRE')),
    foyer_id  UUID NOT NULL REFERENCES foyer (id)
);

CREATE INDEX idx_utilisateur_foyer ON utilisateur (foyer_id);
CREATE INDEX idx_article_foyer ON article (foyer_id);