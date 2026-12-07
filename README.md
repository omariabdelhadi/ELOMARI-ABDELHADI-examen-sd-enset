# POC Bancaire - Micro-services CQRS & Event Sourcing

Preuve de concept d'une application web permettant aux clients d'une banque de gérer leurs **bénéficiaires** et leurs **virements**, construite avec des micro-services, les patterns **CQRS** et **Event Sourcing**, et un **assistant conversationnel** connecté aux services métier via **MCP** (Model Context Protocol).

**Auteur :** EL OMARI Abdelhadi, projet d'examen de Systèmes Distribués (ENSET)

---

## Sommaire

1. [Avancement](#avancement)
2. [Technologies](#technologies)
3. [Architecture](#architecture)
4. [Structure du dépôt](#structure-du-dépôt)
5. [Prérequis](#prérequis)
6. [Démarrage rapide](#démarrage-rapide)
7. [Q2 - Service des bénéficiaires](#q2---service-des-bénéficiaires-beneficiary-service)
8. [Q3 - Service des virements](#q3---service-des-virements-transfer-service)
9. [Q4 - Assistant conversationnel (MCP)](#q4---assistant-conversationnel-chat-bot-service)
10. [Dépannage](#dépannage)
11. [Suite du projet](#suite-du-projet)

---

## Avancement

| Question | Contenu | État |
|---|---|---|
| Q1 | Architecture technique et diagramme de classes | Voir [Architecture](#architecture) |
| Q2 | Service de gestion des bénéficiaires (CQRS + Event Sourcing) | Terminé |
| Q3 | Service de gestion des virements (CQRS + Event Sourcing) | Terminé |
| Q4 | Assistant conversationnel `chat-bot-service` + MCP | Terminé |
| Q5 | Services techniques (Config, Discovery, Gateway) | À venir |
| Q6 | Interface web (Angular) | À venir |
| Q7 | Pipeline DevOps (Docker, Compose, GitHub Actions) | À venir |
| Q8 | Solution de sécurité | À venir |

---

## Technologies

| Domaine | Technologie |
|---|---|
| Langage / build | Java 17, Maven (monorepo multi-modules) |
| Framework | Spring Boot 3.5.x |
| CQRS / Event Sourcing | Axon Framework 4.11 |
| Broker de messages + Event Store | Axon Server |
| Base de lecture | H2 (en mémoire) |
| Intelligence artificielle | Spring AI, OpenAI (`gpt-4o-mini`) |
| Protocole d'outils IA | MCP (Model Context Protocol), transport SSE |
| Documentation API | Springdoc OpenAPI (Swagger UI) |
| Conteneurisation | Docker, Docker Compose |
| Tests | JUnit 5, Axon `AggregateTestFixture` |

---

## Architecture

### Vue d'ensemble

```mermaid
flowchart LR
    U[Client web / Swagger] -->|REST| BS[beneficiary-service :8081]
    U -->|REST| TS[transfer-service :8082]
    U -->|POST /chat| CB[chat-bot-service :8083]

    BS <-->|commandes, événements, queries| AX[(Axon Server\nBroker + Event Store)]
    TS <-->|commandes, événements, queries| AX

    BS --- H1[(H2 beneficiary_db)]
    TS --- H2[(H2 transfer_db)]

    CB -->|MCP SSE - lecture seule| BS
    CB -->|MCP SSE - lecture seule| TS
    CB -->|API| OAI[OpenAI]
```

### Principe CQRS + Event Sourcing

Chaque service métier est découpé en deux parties indépendantes :

| Package | Rôle |
|---|---|
| `coreapi` | Commandes, événements, queries et DTO |
| `commands` | Agrégat Axon (Event Sourcing), règles métier, contrôleur REST d'écriture |
| `query` | Projection (`@EventHandler`) vers H2, query handlers, contrôleur REST de lecture |

```mermaid
sequenceDiagram
    participant C as Client
    participant CC as Contrôleur de commandes
    participant A as Agrégat (règles métier)
    participant ES as Axon Server (Event Store)
    participant P as Projection
    participant DB as H2 (lecture)
    participant QC as Contrôleur de queries

    C->>CC: POST / PUT / DELETE
    CC->>A: Commande (CommandGateway)
    A->>A: Vérification des règles métier
    A->>ES: Événement stocké
    ES->>P: Événement publié
    P->>DB: Mise à jour du modèle de lecture
    C->>QC: GET
    QC->>DB: Query (QueryGateway)
    DB-->>C: Résultat
```

- **Event Store :** l'état des agrégats n'est jamais stocké directement. Il est reconstruit à partir des événements conservés dans Axon Server.
- **Modèle de lecture :** H2 en mémoire. Au redémarrage, la projection est reconstruite par rejeu des événements d'Axon Server.

---

## Structure du dépôt

```
.
├── pom.xml                  # POM parent (dépendances et versions)
├── infra/
│   ├── docker-compose.yml   # Axon Server (mode développement)
│   └── README.md
├── beneficiary-service/     # Q2 - port 8081
├── transfer-service/        # Q3 - port 8082
└── chat-bot-service/        # Q4 - port 8083
```

---

## Prérequis

- JDK 17 ou supérieur
- Maven (ou celui d'IntelliJ IDEA)
- Docker Desktop
- Une clé API OpenAI (pour le chatbot uniquement)

---

## Démarrage rapide

### 1. Lancer Axon Server

```bash
cd infra
docker compose up -d
```

Interface : http://localhost:8024 (le contexte `default` doit exister)

### 2. Compiler le projet

À la racine du dépôt :

```bash
mvn clean package -DskipTests
```

### 3. Lancer les services (IntelliJ : flèche verte ▶ sur la classe principale)

| Service | Classe principale | Port | Swagger |
|---|---|---|---|
| beneficiary-service | `BeneficiaryServiceApplication` | 8081 | http://localhost:8081/swagger-ui.html |
| transfer-service | `TransferServiceApplication` | 8082 | http://localhost:8082/swagger-ui.html |
| chat-bot-service | `ChatBotServiceApplication` | 8083 | http://localhost:8083/swagger-ui.html |

### 4. Lancer les tests

```bash
mvn test
```

---

## Q2 - Service des bénéficiaires (`beneficiary-service`)

Gère les bénéficiaires d'un client : **id, nom, prénom, RIB, type de personne** (`PHYSICAL` ou `MORAL`).

- **Port :** 8081
- **Base H2 :** `jdbc:h2:mem:beneficiary_db` (console : http://localhost:8081/h2-console, utilisateur `sa`)

### Endpoints

| Méthode | URL | Description |
|---|---|---|
| POST | `/commands/beneficiaries` | Créer un bénéficiaire |
| PUT | `/commands/beneficiaries/{id}` | Modifier un bénéficiaire |
| DELETE | `/commands/beneficiaries/{id}` | Supprimer un bénéficiaire |
| GET | `/queries/beneficiaries` | Lister les bénéficiaires |
| GET | `/queries/beneficiaries/{id}` | Détail d'un bénéficiaire |
| GET | `/queries/beneficiaries/rib/{rib}` | Recherche par RIB |
| GET | `/queries/beneficiaries/{id}/events` | Historique des événements (Event Sourcing) |

### Commandes et événements

| Commande | Événement produit |
|---|---|
| `CreateBeneficiaryCommand` | `BeneficiaryCreatedEvent` |
| `UpdateBeneficiaryCommand` | `BeneficiaryUpdatedEvent` |
| `DeleteBeneficiaryCommand` | `BeneficiaryDeletedEvent` |

### Règles métier (vérifiées dans l'agrégat)

1. Le nom est obligatoire. Le prénom est obligatoire pour une personne physique. Pour une personne morale, le nom est la raison sociale.
2. **Validité du RIB** : le RIB doit contenir exactement **24 chiffres** et respecter la **clé de contrôle modulo 97** (le nombre de 24 chiffres doit être divisible par 97). Pour le POC, la réponse du service REST de validation est simulée par une **méthode privée**. Un RIB invalide donne une erreur **400**.
3. Un RIB déjà utilisé par un autre bénéficiaire est refusé (**409**).
4. Un bénéficiaire supprimé ne peut plus être modifié.

### Exemples de RIB pour les tests

| RIB | Résultat |
|---|---|
| `970000000000000000000000` | Valide |
| `970000000000000000000001` | Invalide (clé de contrôle fausse) |

### Exemple de requête

```json
{
  "firstName": "Ahmed",
  "lastName": "Alaoui",
  "rib": "970000000000000000000000",
  "personType": "PHYSICAL"
}
```

### Tests unitaires

Tests écrits avec `AggregateTestFixture` d'Axon : création valide, RIB invalide, RIB de longueur incorrecte, prénom manquant pour une personne physique, modification, modification après suppression.

```bash
mvn test -pl beneficiary-service
```

---

## Q3 - Service des virements (`transfer-service`)

Gère les virements : **id, id du bénéficiaire, RIB du compte débité, montant, description, date, type** (`NORMAL` ou `INSTANT`) **et état** (`PENDING`, `EXECUTED`, `REJECTED`, `CANCELED`).

- **Port :** 8082
- **Base H2 :** `jdbc:h2:mem:transfer_db` (console : http://localhost:8082/h2-console, utilisateur `sa`)

### Endpoints

| Méthode | URL | Description |
|---|---|---|
| POST | `/commands/transfers` | Créer un virement (état `PENDING`) |
| PUT | `/commands/transfers/{id}/execute` | Exécuter le virement |
| PUT | `/commands/transfers/{id}/reject` | Rejeter le virement |
| PUT | `/commands/transfers/{id}/cancel` | Annuler le virement |
| GET | `/queries/transfers` | Lister les virements |
| GET | `/queries/transfers/{id}` | Détail d'un virement |
| GET | `/queries/transfers/status/{status}` | Virements par état |
| GET | `/queries/transfers/beneficiary/{beneficiaryId}` | Virements par bénéficiaire |
| GET | `/queries/transfers/{id}/events` | Historique des événements |

### Commandes et événements

| Commande | Événement produit |
|---|---|
| `CreateTransferCommand` | `TransferCreatedEvent` |
| `ExecuteTransferCommand` | `TransferExecutedEvent` |
| `RejectTransferCommand` | `TransferRejectedEvent` |
| `CancelTransferCommand` | `TransferCanceledEvent` |

### Règles métier à la création

1. Le montant doit être **strictement supérieur à 100 DH**, sinon erreur **400**.
2. Le **solde du compte source doit couvrir le montant**. La vérification est simulée par une **méthode privée** (solde déterministe selon le RIB). Un solde insuffisant est refusé.
3. `beneficiaryId`, `sourceRib`, `description` et `type` sont obligatoires.

> Pour le POC, l'existence du bénéficiaire n'est pas vérifiée auprès de `beneficiary-service`.

### Transitions d'état autorisées

```mermaid
stateDiagram-v2
    [*] --> PENDING : création
    PENDING --> EXECUTED : execute
    PENDING --> REJECTED : reject
    PENDING --> CANCELED : cancel
    EXECUTED --> [*]
    REJECTED --> [*]
    CANCELED --> [*]
```

| État actuel | EXECUTED | REJECTED | CANCELED |
|---|---|---|---|
| PENDING | Autorisé | Autorisé | Autorisé |
| EXECUTED | Refusé | Refusé | Refusé |
| REJECTED | Refusé | Refusé | Refusé |
| CANCELED | Refusé | Refusé | Refusé |

Les états `EXECUTED`, `REJECTED` et `CANCELED` sont **finaux**. Toute autre transition est refusée avec une erreur **409**.

### Exemple de requête

```json
{
  "beneficiaryId": "UUID-DU-BENEFICIAIRE",
  "sourceRib": "RIB-DE-TEST-DU-README-DU-MODULE",
  "amount": 500,
  "description": "Loyer",
  "type": "NORMAL"
}
```

Les RIB de test (solde suffisant / insuffisant) sont indiqués dans `transfer-service/README.md`.

### Tests unitaires

Création valide, montant égal ou inférieur à 100 (refusé), solde insuffisant (refusé), chaque transition autorisée et chaque transition interdite (par exemple `EXECUTED -> CANCELED`, double exécution).

```bash
mvn test -pl transfer-service
```

---

## Q4 - Assistant conversationnel (`chat-bot-service`)

Un chatbot basé sur **OpenAI** répond aux questions de l'utilisateur sur ses bénéficiaires et ses virements. Il accède aux données via le protocole **MCP**, uniquement sur la **partie lecture** (Query) des services métier. Il est en **lecture seule** : il ne peut ni créer, ni modifier, ni supprimer, ni exécuter quoi que ce soit.

- **Port :** 8083
- **Modèle :** OpenAI `gpt-4o-mini` (configurable par propriété)
- **Mémoire :** historique de conversation en mémoire, par `conversationId`

### Architecture MCP

```mermaid
flowchart LR
    U[Utilisateur\nSwagger / Frontend] -->|POST /chat| CB[chat-bot-service\nSpring AI ChatClient\n+ client MCP]
    CB <-->|API| OAI[OpenAI]

    CB -->|MCP SSE| MB[beneficiary-service\nserveur MCP]
    CB -->|MCP SSE| MT[transfer-service\nserveur MCP]

    MB -->|QueryGateway / repository| QB[(Partie Query\nbénéficiaires)]
    MT -->|QueryGateway / repository| QT[(Partie Query\nvirements)]
```

**Déroulement d'une question :**

1. L'utilisateur envoie un message à `POST /chat`.
2. Le `ChatClient` transmet le message, l'historique et la liste des outils MCP au modèle.
3. Le modèle choisit un outil (par exemple `listTransfersByStatus`).
4. Le client MCP appelle le serveur MCP du service concerné, qui lit les données via la partie Query.
5. Le résultat revient au modèle, qui rédige la réponse en français.

### Outils MCP exposés (lecture seule)

| Service | Outil | Rôle |
|---|---|---|
| beneficiary-service | `listBeneficiaries` | Lister tous les bénéficiaires |
| beneficiary-service | `getBeneficiaryById` | Obtenir un bénéficiaire par son id |
| beneficiary-service | `findBeneficiaryByRib` | Trouver un bénéficiaire par son RIB |
| transfer-service | `listTransfers` | Lister tous les virements |
| transfer-service | `getTransferById` | Obtenir un virement par son id |
| transfer-service | `listTransfersByStatus` | Lister les virements par état |
| transfer-service | `listTransfersByBeneficiary` | Lister les virements d'un bénéficiaire |

Aucun outil d'écriture n'est exposé. Les outils sont déclarés dans le sous-package `query.mcp` de chaque service et enregistrés via un `ToolCallbackProvider`.

### Configuration de la clé OpenAI

La clé est lue **uniquement** depuis la variable d'environnement `OPENAI_API_KEY`. Elle n'est jamais écrite dans le code, dans un fichier versionné ni dans les logs.

**PowerShell :**

```powershell
$env:OPENAI_API_KEY="votre_cle"
```

**IntelliJ IDEA :** *Run > Edit Configurations* > `ChatBotServiceApplication` > **Environment variables** > `OPENAI_API_KEY=votre_cle`

Si la clé est absente, l'application affiche un message d'erreur clair au démarrage, sans jamais afficher la clé.

### Endpoint

| Méthode | URL | Description |
|---|---|---|
| POST | `/chat` | Envoyer un message au chatbot |

**Requête :**

```json
{
  "conversationId": "optionnel",
  "message": "Quels virements sont en attente ?"
}
```

**Réponse :**

```json
{
  "conversationId": "7d1c6f0e-....",
  "answer": "Il y a 2 virements en attente : ..."
}
```

Si `conversationId` est omis, il est généré. Il suffit de le renvoyer pour poursuivre la même conversation.

### Comportement du chatbot (prompt système)

- Assistant bancaire qui répond en français.
- Répond **uniquement** à partir des données obtenues via les outils MCP.
- Dit qu'il ne sait pas quand l'information n'est pas disponible.
- N'invente jamais de RIB ni de montant.
- Refuse toute action de modification.

### Exemples de questions

- « Liste tous les bénéficiaires. »
- « Quels virements sont en attente ? »
- « Trouve le bénéficiaire dont le RIB est 970000000000000000000000. »
- « Combien de virements ont été exécutés ? »
- « Donne-moi les virements du bénéficiaire X. »
- « Supprime le bénéficiaire X. » (le chatbot doit refuser)

### Ordre de lancement pour tester

1. Axon Server (Docker)
2. `BeneficiaryServiceApplication` puis `TransferServiceApplication`
3. Créer quelques bénéficiaires et virements via leurs Swagger
4. `ChatBotServiceApplication` (avec `OPENAI_API_KEY` définie)
5. Tester `POST /chat` sur http://localhost:8083/swagger-ui.html

Les appels d'outils MCP apparaissent dans la console du `chat-bot-service`.

---

## Dépannage

| Problème | Solution |
|---|---|
| `AXONIQ-1302 default: not found in any replication group` | Contexte Axon Server cassé. Dans `infra/` : `docker compose down -v` puis `docker compose up -d`. Vérifier que le contexte `default` existe sur http://localhost:8024. |
| Le service ne se connecte pas à Axon Server | Vérifier que Docker Desktop est lancé et que les ports 8024 et 8124 sont libres. |
| `Bénéficiaire introuvable` sur `/events` | L'id utilisé est l'exemple de Swagger. Créer un bénéficiaire, puis copier son vrai id depuis `GET /queries/beneficiaries`. |
| Données perdues après `docker compose down -v` | `-v` supprime les volumes Axon (event store). Il faut recréer les données. |
| Erreur de clé OpenAI au démarrage du chatbot | Définir `OPENAI_API_KEY` (voir la section Q4), puis relancer le service. |
| Les modifications du code ne sont pas prises en compte | Arrêter le service, lancer `mvn clean package -DskipTests`, puis relancer. |

---

## Suite du projet

- **Q5** : services techniques (`config-service`, `discovery-service`, `gateway-service`)
- **Q6** : interface web Angular
- **Q7** : pipeline DevOps (Docker, Docker Compose, GitHub Actions)
- **Q8** : solution de sécurité (authentification, contrôle d'accès, protection des communications)
