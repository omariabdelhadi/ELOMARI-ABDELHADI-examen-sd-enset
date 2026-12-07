# Chat Bot Service

Assistant bancaire en lecture seule, exposé sur le port 8083. Il interroge les serveurs MCP de `beneficiary-service` et `transfer-service` et utilise OpenAI (`gpt-4o-mini` par défaut).

## Architecture MCP

```mermaid
flowchart LR
    U[Client REST] -->|POST /chat| C[chat-bot-service :8083]
    C -->|ChatClient + mémoire par conversation| O[OpenAI]
    C -->|SSE : outils de lecture| B[beneficiary-service :8081]
    C -->|SSE : outils de lecture| T[transfer-service :8082]
    B -->|QueryGateway| BQ[Projection bénéficiaires]
    T -->|QueryGateway| TQ[Projection virements]
```

Les outils MCP permettent de consulter les bénéficiaires et virements. Aucun outil de création ou de modification n'est exposé au chatbot.

## Configuration OpenAI

La clé API doit être fournie uniquement dans la variable d'environnement `OPENAI_API_KEY`. En PowerShell, avant de lancer le service :

```powershell
$env:OPENAI_API_KEY="<votre clé>"
mvn -pl chat-bot-service spring-boot:run
```

Dans IntelliJ IDEA, ouvrez **Run Configuration > Environment variables** et ajoutez `OPENAI_API_KEY` avec votre clé. Si elle est absente, l'application s'arrête avec un message indiquant la variable à définir, sans afficher sa valeur.

Le modèle peut être changé avec `OPENAI_MODEL` (par défaut `gpt-4o-mini`). Les URL des services MCP sont externalisées dans `BENEFICIARY_MCP_URL` et `TRANSFER_MCP_URL` ; leurs valeurs par défaut sont `http://localhost:8081` et `http://localhost:8082`.

## Lancement

Démarrer d'abord Axon Server et les deux services métier, puis le chatbot :

```powershell
mvn -pl chat-bot-service spring-boot:run
```

Swagger UI : <http://localhost:8083/swagger-ui.html>

## API et exemples de questions

`POST http://localhost:8083/chat`, avec un corps JSON tel que :

```json
{
  "conversationId": "conversation-demo",
  "message": "Quels bénéficiaires sont enregistrés ?"
}
```

`conversationId` est facultatif ; le service en génère un s'il est omis. Réutilisez-le pour retrouver la mémoire de cette conversation. La réponse contient `conversationId` et `answer`.

Exemples de questions :

- « Liste les bénéficiaires disponibles. »
- « Recherche le bénéficiaire ayant le RIB 123456789012345678901234. »
- « Quels virements sont en attente ? »
- « Affiche les virements du bénéficiaire `<UUID>`. »

Le chatbot ne réalise aucune opération bancaire et indique lorsqu'il ne dispose pas des données demandées.
