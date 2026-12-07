# transfer-service

Service de virements CQRS et Event Sourcing, port `8082`. Les commandes sont traitées par un agrégat Axon ; les projections de lecture sont stockées dans H2 en mémoire.

## Démarrer

Depuis la racine du dépôt, Axon Server doit être démarré (`docker compose -f infra/docker-compose.yml up -d`), puis lancez :

```bash
mvn -pl transfer-service spring-boot:run
```

Swagger UI : <http://localhost:8082/swagger-ui.html>  
Console H2 : <http://localhost:8082/h2-console> (JDBC URL `jdbc:h2:mem:transfer_db`, utilisateur `sa`, mot de passe vide).

## RIB de test et simulation du solde

Le solde est simulé localement et de façon déterministe à partir du dernier chiffre du RIB source : chiffre pair = `10 000 DH`, chiffre impair = `500 DH`. Ce mécanisme est fictif et ne consulte aucun compte réel.

| RIB source | Solde simulé | Essai |
|---|---:|---|
| `111111111111111111111110` | 10 000 DH | Montant de 250 DH accepté |
| `222222222222222222222221` | 500 DH | Montant de 600 DH refusé |

Le service ne vérifie pas l'existence de `beneficiaryId` auprès de `beneficiary-service` : cette vérification est hors périmètre du POC.

## Transitions d'état

Un virement est créé en état `PENDING`. Les seules transitions autorisées sont :

| État initial | Commande | État final |
|---|---|---|
| `PENDING` | Exécuter | `EXECUTED` |
| `PENDING` | Rejeter | `REJECTED` |
| `PENDING` | Annuler | `CANCELED` |

`EXECUTED`, `REJECTED` et `CANCELED` sont finaux. Toute commande de transition reçue après l'un de ces états renvoie un conflit HTTP 409.

## Exemple de création

```http
POST http://localhost:8082/commands/transfers
Content-Type: application/json

{"beneficiaryId":"8ef0c6c8-ef83-40fd-9b40-93874f4a7d09","sourceRib":"111111111111111111111110","amount":250.00,"description":"Virement mensuel","type":"NORMAL"}
```
