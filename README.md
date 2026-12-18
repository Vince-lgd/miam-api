# miam-api

![CI](https://github.com/Vince-lgd/miam-api/actions/workflows/ci.yml/badge.svg)

API REST de miam, une application de liste de courses partagée par foyer. Chaque utilisateur a son compte, les membres d'un même foyer partagent la même liste, et un foyer ne voit jamais les données d'un autre.

**Démo en ligne : [miam-courses.vercel.app](https://miam-courses.vercel.app)** (créez un compte pour tester : vous aurez votre propre foyer)

Le front Angular est dans le dépôt [miam](https://github.com/Vince-lgd/miam).

## Stack technique

| Domaine     | Technologies                                                           |
| ----------- | ---------------------------------------------------------------------- |
| Langage     | Java 21                                                                |
| Framework   | Spring Boot 4.1, Spring MVC                                            |
| Sécurité    | Spring Security 7, BCrypt, Spring Session JDBC                         |
| Données     | Spring Data JPA, PostgreSQL 17                                         |
| Migrations  | Flyway                                                                 |
| Validation  | Bean Validation (Jakarta), contrainte personnalisée `@TailleMaxOctets` |
| Tests       | JUnit 5, Mockito, AssertJ, MockMvc, `@DataJpaTest`, H2                 |
| Déploiement | Docker (build multi-étapes), Render, Neon                              |

## Fonctionnalités

- **Comptes** : inscription, connexion et déconnexion par session (cookie `HttpOnly`)
- **Foyers** : chaque article appartient à un foyer, et tous ses membres partagent la liste
- **Invitation** : code à usage unique, valable 48 heures, pour rejoindre un foyer existant
- **Gestion des articles** : ajout, modification (quantité, catégorie, coché ou non), suppression
- **Erreurs** au format standard `ProblemDetail` (RFC 9457), avec des messages en français

## Sécurité

La sécurité a été pensée dès la conception, selon le principe de défense en profondeur.

| Menace                                               | Protection                                                                                                                                                                                                                                       |
| ---------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Vol de la base de données                            | Mots de passe hachés avec BCrypt (salé, coût 10)                                                                                                                                                                                                 |
| Accès aux données d'un autre foyer (IDOR, OWASP A01) | Toutes les requêtes filtrées par le foyer de l'utilisateur connecté, lu dans la session et jamais envoyé par le client. Un article d'un autre foyer renvoie un `404`. Prouvé par des tests unitaires et un test d'intégration sur une vraie base |
| CSRF                                                 | Jeton CSRF par cookie (double submit), et cookie de session `SameSite=Lax`                                                                                                                                                                       |
| Vol de session par XSS                               | Cookie de session `HttpOnly` et `Secure`                                                                                                                                                                                                         |
| Fixation de session                                  | Identifiant de session régénéré à la connexion                                                                                                                                                                                                   |
| Force brute                                          | Limitation à 5 échecs de connexion par e-mail sur 15 minutes (`429`)                                                                                                                                                                             |
| Énumération de comptes                               | Message générique « E-mail ou mot de passe incorrect », même comportement (et même temps de réponse) pour un e-mail inconnu                                                                                                                      |
| Assignation de masse                                 | DTO dédiés : le client ne peut jamais choisir l'identifiant ni le foyer d'un article                                                                                                                                                             |
| Divulgation d'informations                           | Aucun message d'exception technique renvoyé au client ; aucune donnée personnelle dans les logs                                                                                                                                                  |
| Entrées malveillantes                                | Validation de toutes les entrées, tailles maximales partout (dont 72 octets pour les mots de passe, limite de BCrypt)                                                                                                                            |
| En-têtes HTTP                                        | HSTS, CSP `default-src 'none'`, `X-Frame-Options`, `Referrer-Policy`, `Permissions-Policy` : note A+ sur securityheaders.com                                                                                                                     |
| Conteneur                                            | Image Docker sans outils de compilation, exécutée avec un utilisateur sans privilèges                                                                                                                                                            |
| Secrets                                              | Uniquement dans des variables d'environnement, jamais dans le code                                                                                                                                                                               |

Politique de mots de passe alignée sur le NIST SP 800-63B (rév. 4) et la recommandation de la CNIL : 12 caractères minimum, sans règle de composition imposée, combinés à la limitation des tentatives.

## Architecture

```mermaid
flowchart LR
    A[Navigateur / PWA] -- HTTPS --> B[Vercel<br/>front Angular]
    B -- réécriture /api --> C[Render<br/>miam-api]
    C -- JDBC + TLS --> D[(Neon<br/>PostgreSQL)]
```

Le front et l'API sont servis depuis la même origine grâce à une réécriture `/api` (proxy de développement en local, Vercel en production) : pas de CORS, et des cookies qui fonctionnent sur tous les navigateurs, Safari compris.

Organisation du code, en couches :

```text
(package racine)
├── config/       Spring Security, authentification
├── controller/   Routes REST
├── dto/          Objets d'entrée et de sortie (records)
├── exception/    Exceptions métier et gestionnaire global (ProblemDetail)
├── model/        Entités JPA
├── repository/   Accès aux données (Spring Data)
├── service/      Logique métier
└── validation/   Contraintes de validation personnalisées
```

## Routes

| Méthode  | Route               | Accès    | Description                                          |
| -------- | ------------------- | -------- | ---------------------------------------------------- |
| `GET`    | `/auth/csrf`        | public   | Obtenir un jeton CSRF                                |
| `POST`   | `/auth/inscription` | public   | Créer un compte (nouveau foyer ou code d'invitation) |
| `POST`   | `/auth/connexion`   | public   | Se connecter                                         |
| `GET`    | `/auth/moi`         | connecté | Utilisateur connecté et son foyer                    |
| `POST`   | `/auth/deconnexion` | connecté | Se déconnecter (session détruite côté serveur)       |
| `GET`    | `/articles`         | connecté | Articles du foyer, triés par nom                     |
| `POST`   | `/articles`         | connecté | Ajouter un article                                   |
| `PUT`    | `/articles/{id}`    | connecté | Modifier un article du foyer                         |
| `DELETE` | `/articles/{id}`    | connecté | Supprimer un article du foyer                        |
| `POST`   | `/foyer/invitation` | connecté | Générer un code d'invitation                         |

Toutes les requêtes qui modifient des données exigent l'en-tête `X-XSRF-TOKEN`.

## Lancer le projet en local

Prérequis : Java 21 et Docker.

```bash
# 1. Démarrer PostgreSQL (port 5433)
docker compose up -d

# 2. Lancer l'API (http://localhost:8080)
./mvnw spring-boot:run        # Windows : .\mvnw.cmd spring-boot:run

# 3. Lancer les tests
./mvnw clean test
```

Au démarrage, Flyway crée ou met à jour le schéma de la base. Hibernate est en mode `validate` : il vérifie que la base correspond aux entités, sans jamais la modifier.

## Tests

26 tests :

- **Tests unitaires des services** (Mockito) : inscription, invitation, connexion, limitation des tentatives, cloisonnement par foyer
- **Tests de contrôleurs** (`@WebMvcTest`, MockMvc) avec la vraie configuration de sécurité : validation, codes HTTP, CSRF, routes protégées, absence de fuite d'informations techniques
- **Test d'intégration** (`@DataJpaTest`) : preuve, sur une vraie base, qu'un foyer ne peut pas atteindre l'article d'un autre foyer

## Configuration

| Variable                 | Rôle                                                                                   | Valeur par défaut (local)               |
| ------------------------ | -------------------------------------------------------------------------------------- | --------------------------------------- |
| `DB_URL`                 | URL JDBC de la base                                                                    | `jdbc:postgresql://localhost:5433/miam` |
| `DB_USER`                | Utilisateur de la base                                                                 | `miam`                                  |
| `DB_PASSWORD`            | Mot de passe de la base                                                                | `miam`                                  |
| `PORT`                   | Port HTTP                                                                              | `8080`                                  |
| `SPRING_PROFILES_ACTIVE` | `prod` en production : cookies `Secure`, logs SQL désactivés, prise en compte du proxy | —                                       |

## Déploiement

- **Neon** : base PostgreSQL 17 (région Francfort), connexion chiffrée (`sslmode=require`)
- **Render** : image construite à partir du `Dockerfile` (build multi-étapes, JRE seul, utilisateur non root), redéployée automatiquement à chaque push sur la branche principale
- Les sessions sont stockées en base (Spring Session JDBC) : elles survivent aux redémarrages et aux mises en veille du service

## Auteur

Vincent Lagarde — développeur full-stack (Angular et Java)
