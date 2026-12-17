# Sécuriser une application Spring et Angular avec Keycloak

Travail à faire du cours Systèmes Distribués : prise en main d'OAuth2 et OIDC avec Keycloak 19 et Postman,
puis sécurité de deux microservices Spring et d'un frontend Angular.

```mermaid
flowchart LR
    U([Utilisateur]) --> A[Angular<br/>4200]
    A -- "connexion OIDC + PKCE" --> K[Keycloak 19<br/>8085]
    A -- "REST + jeton" --> O[order-service<br/>8088]
    A -- "REST + jeton" --> I[inventory-service<br/>8087]
    O -- "OpenFeign + jeton de l'utilisateur" --> I
    O -. "clés publiques" .-> K
    I -. "clés publiques" .-> K
```

| Dossier | Contenu |
|---|---|
| `keycloak` | Realm `bdcc-realm` prêt à importer |
| `postman` | Tests des jetons et des API |
| `inventory-service` | Produits |
| `order-service` | Commandes |
| `angular-front` | Interface web |

## Lancement

Il faut Java 21 (`JAVA_HOME` défini) et Node.js 22 ou plus récent. Les commandes sont pour PowerShell, à la racine du projet.

**1. Keycloak** : télécharger [keycloak-19.0.3.zip](https://github.com/keycloak/keycloak/releases/download/19.0.3/keycloak-19.0.3.zip)
et l'extraire à la racine du projet. Puis :

```powershell
mkdir keycloak-19.0.3\data\import -Force
copy keycloak\bdcc-realm.json keycloak-19.0.3\data\import
$env:JAVA_OPTS_APPEND = "-Dnet.bytebuddy.experimental=true"
.\keycloak-19.0.3\bin\kc.bat start-dev --http-port 8085 --import-realm
```

Keycloak 19 est plus ancien que Java 21 : sans l'option `JAVA_OPTS_APPEND`, il refuse de démarrer. Elle est inutile avec Java 17.
Le port est 8085 car 8080 est souvent déjà pris.

**2. Microservices**, dans un autre terminal :

```powershell
.\mvnw package
foreach ($s in 'inventory-service','order-service') { Start-Process java "-jar $s/target/$s-1.0.0.jar" }
```

**3. Angular** :

```powershell
cd angular-front
npm install
npx ng serve
```

Ouvrir http://localhost:4200.

| Utilisateur | Mot de passe | Rôles | Accès |
|---|---|---|---|
| user1 | 1234 | USER | Commandes |
| admin1 | 1234 | USER, ADMIN | Commandes et produits |

Ces comptes et le secret du client servent seulement en développement.

## Partie 1 : Keycloak et Postman

### Configuration de Keycloak

Le fichier importé fait les étapes 2 à 6. Pour les refaire à la main :

| Étape | Où | Capture |
|---|---|---|
| 1. Compte admin | http://localhost:8085, au premier démarrage | [voir](docs/captures/01-compte-admin.png) |
| 2. Realm `bdcc-realm` | Liste des realms, « Create Realm » | [voir](docs/captures/02-creer-realm.png) |
| 3. Client `ecom-client` | « Clients », puis activer « Client authentication », « Direct access grants » et « Service accounts roles » | [voir](docs/captures/04-client-capacites.png) |
| 4. Utilisateurs | « Users », « Add user », puis mot de passe dans « Credentials » | [voir](docs/captures/07-utilisateurs.png) |
| 5. Rôles `USER` et `ADMIN` | « Realm roles », « Create role » | [voir](docs/captures/06-roles.png) |
| 6. Affectation des rôles | Utilisateur, « Role mapping », « Assign role » | [voir](docs/captures/08-roles-admin1.png) |

Le secret du client se trouve dans son onglet « Credentials » ([capture](docs/captures/05-client-secret.png)).

### Tests avec Postman

Importer `postman/keycloak.postman_collection.json` et lancer les requêtes dans l'ordre.
Toutes appellent `POST /realms/bdcc-realm/protocol/openid-connect/token`, sauf la dernière, qui lit les clés publiques.
La console de Postman affiche le contenu des jetons.

| Test | `grant_type` | Résultat |
|---|---|---|
| Mot de passe | `password` | Access Token et Refresh Token |
| Mot de passe incorrect | `password` | 401 |
| Refresh Token | `refresh_token` | Nouveaux jetons, sans redonner le mot de passe |
| Client ID et Client Secret | `client_credentials` | Access Token seul : il représente l'application, pas un utilisateur |
| Client Secret incorrect | `client_credentials` | 401 |

### Analyse des deux JWT

Un JWT a trois parties séparées par des points : l'en-tête, le contenu et la signature. Le contenu est seulement encodé,
pas chiffré : tout le monde peut le lire, mais la signature empêche de le modifier.

Contenu des jetons obtenus pour `user1` :

| Champ | Sens | Access Token | Refresh Token |
|---|---|---|---|
| `typ` | Type de jeton | `Bearer` | `Refresh` |
| `iss` | Serveur qui l'a créé | `http://localhost:8085/realms/bdcc-realm` | Idem |
| `aud` | Destinataire | Absent | Keycloak lui-même |
| `azp` | Client qui l'a demandé | `ecom-client` | `ecom-client` |
| `sub` | Identifiant de l'utilisateur | Présent | Le même |
| `exp` - `iat` | Durée de validité | 300 s | 1800 s |
| `sid` | Session Keycloak | Présent | Le même |
| `realm_access.roles` | Rôles | `USER` | Absent |
| `preferred_username`, `name`, `email` | Profil | Présents | Absents |

- **Access Token** : envoyé aux API dans l'en-tête `Authorization`. Il contient les rôles, donc l'API n'a pas besoin d'appeler
  Keycloak à chaque requête. Il est court, car il reste valable jusqu'à son expiration même s'il est volé.
- **Refresh Token** : envoyé seulement à Keycloak pour obtenir un nouvel Access Token. Il ne contient ni rôles ni profil.

### Durée des jetons

| Paramètre dans « Realm settings » | Avant | Après | Valeur vérifiée dans la réponse |
|---|---|---|---|
| « Tokens », « Access Token Lifespan » ([capture](docs/captures/09-duree-access-token.png)) | 5 min | 10 min | `expires_in` passe de 300 à 600 |
| « Sessions », « SSO Session Idle » ([capture](docs/captures/10-duree-refresh-token.png)) | 30 min | 60 min | `refresh_expires_in` passe de 1800 à 3600 |

Le realm fourni garde les valeurs de départ.

## Partie 2 : Spring et Angular

### Microservices

Chaque service est un « resource server » OAuth2 : il vérifie la signature et l'expiration du jeton avec les clés publiques
de Keycloak, puis lit les rôles dans `realm_access.roles`.

| Requête | Sans jeton | user1 | admin1 |
|---|---|---|---|
| `GET :8088/api/orders` et `/api/orders/{id}` | 401 | 200 | 200 |
| `GET :8087/api/products/{id}` | 401 | 200 | 200 |
| `GET :8087/api/products` | 401 | 403 | 200 |

`order-service` demande le nom des produits à `inventory-service` avec OpenFeign. Il transmet le jeton reçu :
l'appel garde donc les droits de l'utilisateur.

### Frontend Angular

- Le client `ecom-client-ang` est public : une application dans le navigateur ne peut pas garder un secret. PKCE le remplace.
- `check-sso` reprend la session Keycloak au chargement, sans obliger à se connecter.
- Un intercepteur ajoute le jeton aux requêtes et le renouvelle avant son expiration.
- Les pages sont protégées selon le rôle. C'est une aide à la navigation : la vraie protection est dans les microservices.

### Scénario à tester

1. Ouvrir « Commandes » sans être connecté : Keycloak demande la connexion.
2. Se connecter avec `user1` : les commandes s'affichent.
3. Ouvrir « Produits » : l'accès est refusé.
4. Se déconnecter, puis se connecter avec `admin1` : les produits s'affichent.

| | |
|---|---|
| Sans connexion<br>![](docs/captures/11-angular-anonyme.png) | Connexion avec Keycloak<br>![](docs/captures/12-connexion-keycloak.png) |
| Commandes de `user1`<br>![](docs/captures/13-commandes-user1.png) | Détail d'une commande<br>![](docs/captures/14-detail-commande.png) |
| Produits refusés à `user1`<br>![](docs/captures/15-produits-refuses-user1.png) | Accueil de `admin1`<br>![](docs/captures/16-accueil-admin1.png) |
| Produits pour `admin1`<br>![](docs/captures/17-produits-admin1.png) | |
