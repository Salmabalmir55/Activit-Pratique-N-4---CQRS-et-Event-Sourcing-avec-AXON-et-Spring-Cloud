# Activité Pratique N°4 – CQRS et Event Sourcing avec Axon et Spring Cloud

Application de gestion de comptes bancaires construite avec les patterns **Event Sourcing** et **CQRS** (*Command Query Responsibility Segregation*), avec Spring Boot, Axon Framework et Axon Server. Elle permet de créer un compte, de l'activer, d'effectuer des opérations (crédit et débit), de modifier son statut, de consulter le relevé et de suivre les transactions en temps réel.

## Principe

- **Côté commande** : les requêtes REST sont transmises sous forme de commandes par le `CommandGateway`. L'agrégat `AccountAggregate` vérifie les règles métier (solde positif, compte activé, solde suffisant) puis émet des événements, enregistrés dans l'Event Store. L'état de l'agrégat est ensuite mis à jour par les `@EventSourcingHandler`.
- **Côté lecture** : des `@EventHandler` écoutent les événements et les projettent dans une base relationnelle dédiée à la lecture (entités JPA `Account` et `AccountOperation`). Les requêtes passent par le `QueryGateway` et sont traitées par des `@QueryHandler`.
- **Temps réel** : un flux SSE (`Flux` de Project Reactor) alimenté par `QueryUpdateEmitter` pousse chaque nouvelle opération vers le client.
- **Axon Server** : broker dédié (gRPC) pour l'Event Store et le dispatching des commandes, événements et requêtes dans une architecture distribuée.

## Environnement et versions

| Outil | Version |
|---|---|
| JDK | 21 |
| Maven | 3.9 (Maven Wrapper inclus : `mvnw` / `mvnw.cmd`) |
| Spring Boot | 3.4.4 |
| Spring Cloud | 2024.0.3 |
| Axon Framework | 4.13.2 |
| springdoc-openapi (Swagger UI) | 2.8.6 |
| Bases de données | H2 (par défaut), PostgreSQL |
| IDE | IntelliJ IDEA |

Toutes les versions sont centralisées dans le `pom.xml` parent `net.salma.cqrs:cqrs-axon-app:1.0.0` : il hérite de `spring-boot-starter-parent` 3.4.4 et importe les BOM `spring-cloud-dependencies` et `axon-bom`.

## Modules et dépendances

| Module | Port | Rôle | Dépendances principales |
|---|---|---|---|
| `account-service` | 8081 | Application CQRS / Event Sourcing (commandes, projection, requêtes, SSE) | Spring Web, Data JPA, H2, PostgreSQL, Lombok, Axon Spring Boot Starter, Reactor Core, springdoc, Actuator |
| `discovery-service` | 8761 | Annuaire Eureka | Eureka Server |
| `gateway-service` | 8888 | Passerelle d'API | Spring Cloud Gateway, Eureka Client |

## Organisation du code (`account-service`)

| Package | Contenu |
|---|---|
| `commands.commands` | `BaseCommand<T>` (`@TargetAggregateIdentifier`) et commandes `AddAccountCommand`, `CreditAccountCommand`, `DebitAccountCommand`, `UpdateAccountStatusCommand` |
| `commands.aggregates` | Agrégat `AccountAggregate` (règles métier et `@EventSourcingHandler`) |
| `commands.controllers` | `AccountCommandController` (utilise le `CommandGateway`) |
| `commands.dto` | DTO des requêtes REST de commande |
| `commands.enums` | `AccountStatus` |
| `commands.events` | `BaseEvent<T>` et événements `AccountCreatedEvent`, `AccountActivatedEvent`, `AccountCreditedEvent`, `AccountDebitedEvent`, `AccountStatusUpdatedEvent` |
| `query.queries` | `GetAllAccountsQuery`, `GetAccountStatementQuery`, `WatchEventQuery` |
| `query.entities` | Entités JPA `Account` et `AccountOperation`, énumération `OperationType` |
| `query.repositories` | Repositories Spring Data |
| `query.handlers` | `AccountEventHandler` (projection) et `AccountQueryHandler` |
| `query.controllers` | `AccountQueryController` (utilise le `QueryGateway`) |
| `query.dto` | `AccountStatementResponseDTO` |
| `exceptions` | Exceptions métier et traduction en codes HTTP |

## Construire et tester

```bash
./mvnw clean package
```

Sous Windows : `mvnw.cmd clean package`. Ouvrir le dossier racine dans IntelliJ IDEA : le `pom.xml` parent importe tous les modules.

## 1. Côté commande (écriture)

`AccountCommandController` envoie les commandes avec le `CommandGateway`. `AccountAggregate` applique les règles métier : solde initial positif, montant strictement positif, compte activé pour créditer ou débiter, solde suffisant pour débiter. Les événements sont enregistrés dans l'Event Store, qui est la seule source de vérité.

**Création d'un compte** (le compte est créé puis activé) : `POST /commands/account/create`

![Création d'un compte](captures/01-commandes/creation-compte.png)

**Crédit** : `PUT /commands/account/credit`

![Crédit](captures/01-commandes/credit.png)

**Débit** : `PUT /commands/account/debit`

![Débit](captures/01-commandes/debit.png)

**Modification du statut** : `PUT /commands/account/updateStatus`

![Suspension du compte](captures/01-commandes/suspension.png)

**Règle métier : compte non activé** : un compte suspendu ne peut ni être crédité ni débité (HTTP 409).

![Compte non activé](captures/01-commandes/compte-non-active.png)

**Règle métier : solde insuffisant** : la commande est refusée et aucun événement n'est enregistré (HTTP 409).

![Solde insuffisant](captures/01-commandes/solde-insuffisant.png)

**Journal d'événements du compte** : `GET /commands/account/eventStore/{accountId}`. L'état du compte se reconstruit en rejouant ces événements.

![Événements du compte](captures/01-commandes/evenements.png)

## 2. Persistance avec PostgreSQL et Docker Compose

Par défaut l'application utilise une base H2 en mémoire. Le fichier `docker-compose.yml` lance un conteneur PostgreSQL et PgAdmin ; le profil `postgres` (`application-postgres.properties`) bascule la source de données sur PostgreSQL et conserve ainsi l'historique de l'Event Store après un redémarrage.

```bash
docker compose up -d postgres pgadmin
```

Démarrer ensuite `account-service` avec `--spring.profiles.active=postgres`. PgAdmin est accessible sur http://localhost:5050.
