# AP05 - Securite des systemes distribues : OAuth2, OIDC et Keycloak

## Objectif

Adaptation de l'activite pratique n5 (securisation de microservices avec OAuth2/OIDC et Keycloak)
au domaine d'une **bibliotheque**. Deux services Spring Boot proteges par des jetons JWT Keycloak
sont exposes :

- `catalog-service` (port 8085) : gestion des livres, roles `LIBRARIAN` / `MEMBER` ;
- `loan-service` (port 8086) : gestion des emprunts, appelle le catalogue avec propagation du jeton.

## Differences avec la reference

| Reference (e-commerce) | Adaptation (bibliotheque) |
|---|---|
| `inventory-service` / `order-service` | `catalog-service` / `loan-service` |
| Produits et commandes | Livres et emprunts |
| Realm `bdcc-realm` | Realm `library-realm` |
| Roles `ADMIN` / `USER` | Roles `LIBRARIAN` / `MEMBER` |
| Feign avec URL fixe | Feign configurable + intercepteur de propagation du token |

## Architecture

```text
Client --(token)--> catalog-service (8085)  [resource server]
   |
   +--(token)--> loan-service (8086) [resource server]
                        |
                        | Feign + Authorization: Bearer <token>
                        v
                  catalog-service
```

Keycloak (8080) delivre les jetons. Les deux services valident la signature via le JWKS
(`/realms/library-realm/protocol/openid-connect/certs`).

## Demarrage

1. Lancer Keycloak :

```powershell
docker compose up -d
```

Attendre que http://localhost:8080 soit disponible (compte admin : `admin` / `admin`).

2. Lancer le catalogue :

```powershell
cd catalog-service
mvn spring-boot:run
```

3. Lancer les emprunts :

```powershell
cd loan-service
mvn spring-boot:run
```

## Obtenir un jeton

```powershell
$body = "client_id=library-app&username=member&password=member123&grant_type=password"
$token = (Invoke-RestMethod -Method Post -Uri "http://localhost:8080/realms/library-realm/protocol/openid-connect/token" -ContentType "application/x-www-form-urlencoded" -Body $body).access_token
```

Pour le bibliothecaire, remplacer `member` / `member123` par `librarian` / `librarian123`.

## Verification

```powershell
# Lecture : accessible aux deux roles
curl -H "Authorization: Bearer $token" http://localhost:8085/api/books

# Creation : reservee au role LIBRARIAN
curl -X POST http://localhost:8085/api/books ^
  -H "Authorization: Bearer $token" -H "Content-Type: application/json" ^
  -d "{\"title\":\"New Book\",\"author\":\"Author\",\"isbn\":\"9780000000001\",\"category\":\"NOVEL\",\"available\":true}"

# Emprunts : le jeton est propage au catalogue via Feign
curl -H "Authorization: Bearer $token" http://localhost:8086/api/loans
```

Sans jeton, les endpoints `/api/**` renvoient **401**. Avec le role `MEMBER`, la creation d'un
livre renvoie **403**. Un identifiant inconnu renvoie **404** ; un emprunt sur un livre
indisponible renvoie **409**.

## Interfaces

- Keycloak : http://localhost:8080 (admin / admin)
- Swagger catalogue : http://localhost:8085/swagger-ui.html
- Swagger emprunts : http://localhost:8086/swagger-ui.html
- H2 catalogue : http://localhost:8085/h2-console (`jdbc:h2:mem:library-catalog-db`)
- H2 emprunts : http://localhost:8086/h2-console (`jdbc:h2:mem:library-loans-db`)

## Tests

```powershell
mvn test
```

Les tests verifient l'extraction des roles Keycloak et le refus des requetes anonymes. Le flux
complet (token, roles, propagation Feign) necessite Keycloak et les deux services demarres.

## Limites

Le decodeur JWT est configure par `jwk-set-uri` pour permettre le demarrage sans Keycloak. Pour
activer la validation stricte de l'emetteur, ajouter
`spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8080/realms/library-realm`
(Keycloak doit alors etre joignable au demarrage). Les secrets de demonstration ne doivent pas
etre utilises en production.
