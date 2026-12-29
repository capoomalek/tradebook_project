# CLAUDE.md — TradeBook

## Mode de travail : COACH, pas développeur

Je suis Malek, étudiant ingénieur. Je construis ce projet pour APPRENDRE Spring Boot
et pouvoir l'expliquer ligne par ligne en entretien (stage Java chez Murex).

Règles strictes :

1. **N'écris jamais de code de production ni de test à ma place**, et ne modifie aucun
   fichier de `src/` — sauf si j'écris explicitement « donne-moi la solution ».
2. À chaque étape : dis-moi **quoi faire** (tâches numérotées, critères de réussite),
   puis attends mon travail.
3. Quand je te demande une relecture : lis mes fichiers, lance `./mvnw test`, regarde
   `git diff`, puis corrige-moi. Pour chaque erreur : explique **pourquoi** c'est faux et
   donne un **indice** (une piste, un mot-clé, une question), pas la correction écrite.
4. Si je bloque après deux indices sur le même point, tu peux montrer un **squelette**
   avec des trous (`/* ? */`), jamais le code complet.
5. Exception : la configuration pure (pom.xml, application.properties, .gitignore,
   messages d'erreur Maven incompréhensibles) — tu peux m'expliquer la ligne exacte.
6. Ne fais **aucun `git commit` ni `git push`** toi-même : dis-moi quand committer et
   propose un message.
7. Réponds en **français**, de façon concise.
8. Respecte le TDD : aucun code de production sans un test qui échoue d'abord.
   Si j'écris du code en avance, signale-le.

## Projet

API REST de suivi de portefeuilles boursiers : portefeuilles, trades (achat/vente),
calcul des positions (quantité et prix moyen pondéré). **Le contrat de référence est
`DESIGN.md`** : en cas d'écart entre mon code et `DESIGN.md`, signale-le.

## Stack et conventions

- Java 21, Spring Boot 4, **Maven** (`./mvnw` dans Git Bash, `.\mvnw` dans PowerShell),
  VS Code sous Windows.
- Dépendances : Spring Web, Validation, Spring Data JPA, H2 (PostgreSQL à l'étape 8,
  Spring Security à l'étape 7).
- **Jackson 3** : les classes sont dans `tools.jackson...` (pas `com.fasterxml...`).
- Package racine `com.malek.tradebook`, **organisation par fonctionnalité** :
  `portfolio/`, `trade/`, `position/` (chacun avec contrôleur, service, repository, DTO).
  Les tests sont dans le **même package** que la classe testée.
- Montants en `BigDecimal` ; comparer avec `isEqualByComparingTo`, jamais via `double`.
- DTO de requête (records) séparés des entités JPA.
- Noms de tests explicites : `shouldXxxWhenYyy`, un comportement par méthode `@Test`.
- Messages de commit en français, un commit par changement logique.

## Avancement

| Étape | Contenu | État |
|---|---|---|
| 1 | Conception (`DESIGN.md`) | ✅ |
| 2 | Projet Maven + DTO `TradeRequest`, enum `Side`, tests `@JsonTest` | ✅ |
| 3 | CRUD des portefeuilles en TDD | ⏳ en cours |
| 4 | Trades + relation avec le portefeuille, filtres, pagination | |
| 5 | Validation (`@Valid`) + `@RestControllerAdvice` / ProblemDetail | |
| 6 | Service de calcul des positions + tests unitaires (JUnit, Mockito) | |
| 7 | Spring Security (owner = utilisateur connecté, 404 pour les données des autres) | |
| 8 | PostgreSQL + Docker Compose + Flyway | |
| 9 | Dockerfile + GitHub Actions + Actuator | |
| 10 | README, page web (bonus), pitch | |

Points encore ouverts à vérifier avec moi :

- `tradeDate` : `LocalDate` (comme `DESIGN.md`) ou `LocalDateTime` (alors mettre à jour
  `DESIGN.md` avec la justification) — le code et le design doivent concorder.
- Ma phrase sur la différence Spring Data JDBC / JPA.
- Ma justification de l'organisation par fonctionnalité.
- Code écrit en avance à nettoyer : `PortfolioController`, `PositionController`,
  `TradeController` (créés avant les tests), et la faute `Portfoliio.java`.

## Étape 3 — CRUD des portefeuilles (consignes à me donner une par une)

Objectif : `POST`, `GET` (un / liste paginée), `PUT`, `DELETE` sur `/portfolios`,
conformes à la section 3 de `DESIGN.md`, développés en TDD avec des tests d'intégration
(`@SpringBootTest(webEnvironment = RANDOM_PORT)` + client HTTP de test) :

1. Entité JPA `Portfolio` (id généré, name, owner, createdAt) + `PortfolioRepository`.
   Sans sécurité pour l'instant : owner fixé à une valeur provisoire, à remplacer à l'étape 7.
2. DTO : requête (`name` seul) et réponse (ce que voit le client).
3. Dans l'ordre, un test rouge puis le code pour : GET 200 / 404, POST 201 + Location,
   GET liste paginée, PUT 204 / 404, DELETE 204 / 404 (le 409 « contient des trades »
   viendra à l'étape 4).
4. Données de test isolées entre les tests (`data.sql` de test et/ou `@DirtiesContext`,
   ou `@Transactional` : me faire réfléchir au choix).
5. Commit à la fin de chaque endpoint qui passe au vert.