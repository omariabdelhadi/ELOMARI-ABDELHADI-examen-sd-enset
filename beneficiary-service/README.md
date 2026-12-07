# beneficiary-service

Service de gestion des bénéficiaires, port `8081`, avec commandes Axon, projection de lecture H2 en mémoire et documentation OpenAPI.

## Démarrer

Depuis la racine, démarrez d’abord Axon Server avec `docker compose -f infra/docker-compose.yml up -d`, puis :

```bash
mvn -pl beneficiary-service spring-boot:run
```

Swagger UI : <http://localhost:8081/swagger-ui.html>  
Console H2 : <http://localhost:8081/h2-console> (JDBC URL `jdbc:h2:mem:beneficiary_db`, utilisateur `sa`, mot de passe vide).

## RIB pour les essais Swagger

Les RIB valides doivent avoir exactement 24 chiffres et leur valeur entière doit être divisible par 97.

| RIB | Résultat |
|---|---|
| `123456789012345678901234` | Valide (reste 0 modulo 97) |
| `000000000000000000000000` | Valide (reste 0 modulo 97) |
| `123456789012345678901235` | Invalide (reste 1 modulo 97) |
| `12345678901234567890126` | Invalide (longueur 23) |

La projection H2 est reconstruite au redémarrage par rejeu des événements conservés dans l’event store d’Axon Server. La base H2 étant en mémoire, ses données de lecture ne sont pas conservées entre les exécutions.
