# DESIGN — TradeBook API (v1)

API REST de suivi de portefeuilles boursiers : un utilisateur enregistre ses achats
et ventes d'actions, l'API refuse les opérations incohérentes et calcule ses positions.

## 0. Périmètre

**Dans la v1**

- CRUD des portefeuilles.
- Enregistrement et consultation des trades (filtres + pagination).
- Calcul des positions (quantité détenue et prix moyen pondéré d'achat par titre).
- Sécurité : chaque utilisateur ne voit que ses portefeuilles.

**Hors périmètre v1** (bonus possibles plus tard)

- Une seule devise (EUR) ; pas de change.
- Pas de cours en temps réel ni de valeur de marché.
- Pas de plus ou moins-values réalisées, frais de courtage ni dividendes.
- Actions entières uniquement (pas de fractions).

## 1. Ressources

### Portfolio

| Champ     | Type Java | Fourni par                     | Obligatoire | Contraintes                         |
|-----------|-----------|--------------------------------|-------------|-------------------------------------|
| id        | Long      | serveur                        | —           | généré par la base                  |
| name      | String    | client                         | oui         | 1 à 50 caractères, non vide         |
| owner     | String    | serveur (utilisateur connecté) | —           | jamais accepté depuis le corps JSON |
| createdAt | Instant   | serveur                        | —           | date et heure de création           |

Les trades **ne font pas partie** du JSON d'un portefeuille : ils ont leur propre
endpoint, paginé (un portefeuille peut contenir des milliers de trades).

### Trade

| Champ       | Type Java  | Fourni par | Obligatoire | Contraintes                                          |
|-------------|------------|------------|-------------|------------------------------------------------------|
| id          | Long       | serveur    | —           | généré                                               |
| portfolioId | Long       | URL        | oui         | le portefeuille doit exister et appartenir à l'utilisateur |
| symbol      | String     | client     | oui         | 1 à 12 caractères : majuscules, chiffres, point (`AAPL`, `AIR.PA`) |
| side        | enum Side  | client     | oui         | `BUY` ou `SELL` uniquement                           |
| quantity    | int        | client     | oui         | ≥ 1 (actions entières)                               |
| price       | BigDecimal | client     | oui         | > 0, au plus 2 décimales                             |
| tradeDate   | LocalDateTime  | client     | oui         | pas dans le futur                                    |
| createdAt   | Instant    | serveur    | —           | instant d'enregistrement                             |

**Justification des types**

- `price` en **BigDecimal** : les montants doivent être exacts au centime.
  `double` ne représente pas exactement 0,1 (`0.1 + 0.2 = 0.30000000000000004`) ;
  `BigInteger` ou `Long` ne gèrent pas les décimales (sauf à compter en centimes).
- `quantity` en **int** : actions entières dans la v1 ; `int` (jusqu'à 2,1 milliards)
  suffit largement.
- `side` en **enum** `Side { BUY, SELL }` : toute autre valeur est rejetée
  automatiquement (400), impossible d'avoir `"achat"` ou `"Buy"` en base.
- `tradeDate` fournie par le **client** : on enregistre souvent des opérations passées.
  `createdAt` (serveur) sert à départager deux trades de la même date.

## 2. Relation

```mermaid
erDiagram
    PORTFOLIO ||--o{ TRADE : contient
    PORTFOLIO {
        Long id PK
        String name
        String owner
        Instant createdAt
    }
    TRADE {
        Long id PK
        Long portfolio_id FK
        String symbol
        String side
        int quantity
        BigDecimal price
        LocalDateTime tradeDate
        Instant createdAt
    }
```

- Un portefeuille contient 0..n trades ; un trade appartient à exactement 1 portefeuille.
- **Suppression d'un portefeuille** : refusée (**409 Conflict**) s'il contient des trades.
  Raison : dans une application financière, on ne détruit pas un historique
  d'opérations par erreur. Un portefeuille vide peut être supprimé (204).
- **Les trades sont immuables** : pas de modification ni de suppression dans la v1.
  Pour corriger une erreur, on enregistre un trade inverse. Raison : garder une trace
  complète (audit), et éviter qu'un achat supprimé rende invalide une vente déjà faite.

## 3. Endpoints

Toutes les routes exigent d'être authentifié (sinon **401**).
Un portefeuille ou un trade qui n'existe pas **ou appartient à un autre utilisateur**
renvoie **404** (on ne révèle pas son existence).

**Choix d'URL** : les trades sont créés et listés **sous leur portefeuille**
(`/portfolios/{id}/trades`), car un trade n'existe pas sans portefeuille et on les
consulte presque toujours portefeuille par portefeuille. Les positions sont une
**sous-ressource calculée** du portefeuille (`/portfolios/{id}/positions`) : elles ne
sont pas stockées, elles sont calculées à partir des trades à chaque lecture.

| Méthode | URL                                                    | Corps envoyé                                   | Succès                    | Erreurs                                                    |
|---------|--------------------------------------------------------|------------------------------------------------|---------------------------|------------------------------------------------------------|
| POST    | `/portfolios`                                          | `name`                                         | 201 + `Location`          | 400 nom invalide                                           |
| GET     | `/portfolios?page=&size=`                              | —                                              | 200 + liste (les siens)   | —                                                          |
| GET     | `/portfolios/{id}`                                     | —                                              | 200                       | 404                                                        |
| PUT     | `/portfolios/{id}`                                     | `name`                                         | 204                       | 400 · 404                                                  |
| DELETE  | `/portfolios/{id}`                                     | —                                              | 204                       | 404 · 409 contient des trades                              |
| POST    | `/portfolios/{id}/trades`                              | `symbol`, `side`, `quantity`, `price`, `tradeDate` | 201 + `Location`      | 400 champ invalide · 404 portefeuille · 409 vente à découvert |
| GET     | `/portfolios/{id}/trades?symbol=&side=&from=&to=&page=&size=&sort=` | —                                 | 200 + liste paginée       | 400 filtre invalide (ex. `from` après `to`) · 404          |
| GET     | `/portfolios/{id}/trades/{tradeId}`                    | —                                              | 200                       | 404                                                        |
| GET     | `/portfolios/{id}/positions`                           | —                                              | 200 + liste               | 404                                                        |
| GET     | `/portfolios/{id}/positions/{symbol}`                  | —                                              | 200                       | 404 portefeuille ou aucune position sur ce titre           |

Tri par défaut de la liste des trades : `tradeDate` décroissante (les plus récents d'abord).

## 4. Exemples JSON

**Requête** : `POST /portfolios/1/trades`

```json
{
  "symbol": "AAPL",
  "side": "BUY",
  "quantity": 10,
  "price": 100.00,
  "tradeDate": "2026-12-01"
}
```

**Réponse** : `201 Created`, en-tête `Location: /portfolios/1/trades/42`, sans corps.

**Réponse** : `GET /portfolios/1/positions`

```json
[
  {
    "symbol": "AAPL",
    "quantity": 25,
    "averagePrice": 175.0000,
    "costBasis": 4375.00
  },
  {
    "symbol": "MSFT",
    "quantity": 5,
    "averagePrice": 410.5000,
    "costBasis": 2052.50
  }
]
```

- `averagePrice` : prix moyen pondéré d'achat des titres encore détenus (4 décimales).
- `costBasis` : coût d'acquisition de ce qui est détenu = `quantity × averagePrice` (2 décimales).
- Une position à 0 n'apparaît pas dans la liste.

**Réponse d'erreur** (même forme partout, format ProblemDetail) :

```json
{
  "status": 409,
  "title": "Conflict",
  "detail": "Vente impossible : 15 AAPL détenus au 2026-12-03, 20 demandés"
}
```

## 5. Règles métier

1. **Pas de vente à découvert** : après ajout d'un trade, la quantité détenue de chaque
   titre, calculée dans l'ordre chronologique (`tradeDate`, puis `createdAt`), ne doit
   **jamais** devenir négative à aucune date → sinon 409.
   (Une vente antidatée est donc vérifiée par rapport à ce qui était détenu à sa date.)
2. `quantity` ≥ 1 et `price` > 0 → sinon 400.
3. `tradeDate` ne peut pas être dans le futur → sinon 400.
4. `symbol` respecte le format défini et est enregistré en majuscules → sinon 400.
5. Un portefeuille contenant des trades ne peut pas être supprimé → 409.
6. Les trades ne sont ni modifiables ni supprimables (correction par trade inverse).
7. Un utilisateur ne voit et ne modifie que ses portefeuilles et leurs trades ;
   le propriétaire vient toujours de l'utilisateur connecté → sinon 404.

## 6. Calcul des positions

**Méthode : prix moyen pondéré (PMP)**

- **Achat** : nouveau prix moyen =
  (quantité détenue × prix moyen + quantité achetée × prix d'achat) ÷ (nouvelle quantité).
- **Vente** : la quantité baisse, **le prix moyen ne change pas**
  (on retire des titres au coût moyen ; le coût des titres restants est inchangé).
- **Retour à 0** : la position est remise à zéro ; un rachat repart du prix de ce rachat.
- **Arrondi** : prix moyen à 4 décimales (`RoundingMode.HALF_UP`) ; `costBasis` à 2 décimales.

**Scénario de test** (portefeuille 1, titre AAPL)

| # | Date       | Trade            | Quantité après | Prix moyen après | costBasis | Calcul                                   |
|---|------------|------------------|----------------|------------------|-----------|------------------------------------------|
| 1 | 2026-12-01 | BUY 10 @ 100.00  | 10             | 100.0000         | 1000.00   | 10 × 100 / 10                            |
| 2 | 2026-12-05 | BUY 30 @ 200.00  | 40             | 175.0000         | 7000.00   | (1000 + 6000) / 40                       |
| 3 | 2026-12-10 | SELL 15 @ 220.00 | 25             | 175.0000         | 4375.00   | vente : prix moyen inchangé, 25 × 175    |
| 4 | 2026-12-15 | SELL 25 @ 190.00 | 0              | —                | —         | position soldée, disparaît des positions |
| 5 | 2026-12-20 | BUY 10 @ 180.00  | 10             | 180.0000         | 1800.00   | repart de zéro                           |

**Cas d'erreur à tester**

- Après l'étape 5, `SELL 11 @ 185.00` → **409** (10 détenus, 11 demandés).
- Au départ, ajouter `SELL 15 @ 150.00` daté du **2026-12-03** alors que seuls les trades 1
  et 2 existent → **409** : au 2026-12-03, seuls 10 titres étaient détenus (le deuxième
  achat date du 05/12), même si 40 sont détenus aujourd'hui.
- `BUY 0 @ 100.00` → **400** ; `BUY 10 @ -5.00` → **400** ; `side: "HOLD"` → **400**.
- `tradeDate` = demain → **400**.

## 7. Questions ouvertes

- Faut-il une route d'export (CSV) de l'historique ? → pas dans la v1.
- Positions : recalculées à chaque lecture (une seule source de vérité, les trades).
  Si les volumes grossissent, envisager un cache ou une table de positions mise à jour
  à chaque trade.