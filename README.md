# LAB 4 : Authentification JWT avec Spring Security

## Technologies
Java 21, Spring Boot 3, Spring Security, JJWT 0.11.5, Spring Data JPA, MySQL

## Lancement
1. Démarrer MySQL.
2. Mettre le mot de passe MySQL dans `application.properties`.
3. `mvn spring-boot:run` ou exécuter `ShopApplication` dans IntelliJ.

Comptes créés au démarrage : `admin` / `Admin123!` et `manager` / `Manager123!` (à changer).
L’inscription publique crée toujours un `USER`.

## Droits
| Action | USER | MANAGER | ADMIN |
|---|---|---|---|
| Lire produits et catégories | oui | oui | oui |
| Créer un produit | non | oui | oui |
| Modifier ou supprimer produits, gérer catégories | non | non | oui |
| Créer une commande | oui | non | non |
| Lire les commandes | les siennes | toutes | toutes |
| Supprimer une commande | non | non | oui |

## Révocation des JWT (stratégie proposée, non implémentée)
- Access token court (15 min) et refresh token stocké en base, supprimable.
- Liste noire en base des identifiants `jti` jusqu’à leur expiration, vérifiée par le filtre.
- En cas de fuite du secret : rotation de `JWT_SECRET`, ce qui invalide tous les tokens.

Limite actuelle : `/refresh` ne révoque pas l’ancien token et peut être répété sans fin.
Un compte supprimé est en revanche refusé immédiatement, et le rôle est relu en base à chaque requête.

## Screens
<img width="899" height="384" alt="image" src="https://github.com/user-attachments/assets/90a65d46-5638-4a26-8521-4623bb6acbd5" />
<img width="1250" height="730" alt="login-sequence" src="https://github.com/user-attachments/assets/6dd119c3-ddc8-483f-ac3e-6820bec76ef4" />
<img width="1000" height="450" alt="filter-chain" src="https://github.com/user-attachments/assets/f7c0d823-38aa-4a65-9534-3d28709470f2" />
