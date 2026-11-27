# TP3 – Architectures logicielles avancées : parties A et C (configuration centralisée)

Point d'entrée unique (Spring Cloud Gateway), découverte de services (Eureka) et configuration centralisée (Spring Cloud Config).

| Service           | Port | Rôle                                         | Base |
|-------------------|------|----------------------------------------------|------|
| config-service    | 8888 | Serveur de configuration (lit `config-repo/`) | –    |
| discovery-service | 8761 | Registre Eureka                              | –    |
| absence-service   | 8082 | Taux d'absence (REST)                        | H2 `absencesdb` |
| note-service      | 8081 | Notes, moyenne, note finale (REST)           | H2 `notesdb`    |
| gateway-service   | 8080 | Point d'entrée unique (routes `lb://`)       | –    |

Versions : Java 21, Spring Boot 3.5.6, Spring Cloud 2025.0.0.

## Lancer le projet dans IntelliJ

1. **File > Open**, choisir le dossier `tp3-microservices` (le `pom.xml` à la racine), puis **Open as Project**.
2. Attendre que Maven télécharge les dépendances (barre de progression en bas). Si besoin : clic droit sur le `pom.xml` racine > **Maven > Sync Project**.
3. Lancer les 5 applications **dans cet ordre** (triangle vert à gauche de `main`) :
   1. `ConfigServiceApplication` (**en premier** : les autres y lisent leur configuration au démarrage)
   2. `DiscoveryServiceApplication`
   3. `AbsenceServiceApplication`
   4. `NoteServiceApplication`
   5. `GatewayServiceApplication`
4. Ouvrir http://localhost:8761 : les trois services (`ABSENCE-SERVICE`, `NOTE-SERVICE`, `GATEWAY-SERVICE`) doivent apparaître. Les enregistrements prennent environ 30 secondes.

Si un port est déjà utilisé (anciens services du TP1), voir plus bas « Problèmes fréquents ».

## Configuration centralisée

Les services ne contiennent presque plus de configuration : leur `application.properties` ne garde que leur nom et l'adresse du serveur de configuration (`spring.config.import=configserver:http://localhost:8888`). Tout le reste est dans le dossier `config-repo/` :

| Fichier | Contenu |
|---------|---------|
| `application.properties` | Commun à tous : adresse d'Eureka |
| `discovery-service.properties` | Port 8761, pas d'auto-enregistrement |
| `absence-service.properties` | Port 8082, base H2, volume horaire (40 h) |
| `note-service.properties` | Port 8081, base H2 |
| `gateway-service.yml` | Port 8080, routes vers les services |

**Vérifier le serveur de configuration** (après avoir lancé `ConfigServiceApplication`), dans le navigateur :

- http://localhost:8888/absence-service/default : doit afficher le JSON avec `server.port` = 8082 et `absence.volume-horaire` = 40.
- http://localhost:8888/note-service/default, http://localhost:8888/gateway-service/default : même principe.

**Démonstration** : ouvrir `config-repo/absence-service.properties`, changer `absence.volume-horaire=40` en `60`, relancer seulement `AbsenceServiceApplication`. Avec 12 h d'absence, le taux passe de 0.3 à 0.2 sans toucher au code du service.

## Tester avec Postman

1. **Import** de `postman/TP3-Microservices.postman_collection.json`.
2. Lancer les requêtes dans l'ordre : dossier 1, puis 2, puis 3. Tout passe par la gateway (`http://localhost:8080`).
3. Résultats attendus pour l'étudiante de test (CNE `S1219452098`, 12 h d'absence, notes 15 et 13 puis 14 coef. 2) :

| Requête | Résultat |
|---------|----------|
| A1 | 201 |
| A2 (CNE en double) | 409 |
| A3 (données invalides) | 400 |
| A5, A7 | `0.3` (12 / 40) |
| A6 | 404 |
| N1 | 201 |
| N2 | 409 |
| N5 | `14.0` |
| N6 | moyenne 14, taux 0.3, note finale **9.8** |
| N8 | taux 0, note finale 14 (étudiant absent d'absence-service) |
| M2 | taux 0.4, note finale **8.4** |
| M3 | 204 |
| M4 | 404 |
| M5 | taux 0, note finale 14 |

Pour recommencer : arrêter et relancer `absence-service` et `note-service` (les bases H2 sont en mémoire, les ids repartent de 1).

## Répartition de charge (question 5 du TP)

1. Dans IntelliJ : **Run > Edit Configurations**, sélectionner `AbsenceServiceApplication`, clic sur **Copy Configuration** (icône de copie).
2. Dans la copie, nom `AbsenceServiceApplication 8083`, puis **Modify options > Add VM options** et saisir `-Dserver.port=8083`.
3. Lancer cette seconde instance. Sur http://localhost:8761, `ABSENCE-SERVICE` affiche maintenant 2 instances.
4. Dans Postman, envoyer plusieurs fois **A9 - Instance** : le port alterne entre `8082` et `8083`.

Chaque instance a sa propre base H2 en mémoire : les données ajoutées dans l'une n'existent pas dans l'autre (cela explique aussi des 404 aléatoires sur les taux). Pour la démonstration, utiliser A9 uniquement.

## Problèmes fréquents

- **« Port 8081 (ou 8080) was already in use »** : un ancien service du TP1 tourne encore. Dans un terminal : `netstat -ano | findstr :8081`, puis `taskkill /PID <le PID> /F`.
- **Un service s'arrête au démarrage avec « Could not locate PropertySource »** : `config-service` n'est pas lancé ou n'est pas encore prêt. Le lancer en premier, attendre `Started ConfigServiceApplication`, puis relancer le service.
- **http://localhost:8888/... renvoie `{}` ou une liste vide** : `config-service` ne trouve pas le dossier `config-repo`. Vérifier que le dossier est bien à la racine du projet, à côté de `config-service/`.

## Hypothèses

L'énoncé fourni s'arrête à « Les autres opérations … » pour note-service. Ces routes sont donc des ajouts qui ne figurent pas dans l'énoncé visible et qu'il faudra aligner sur la version complète :

- `GET /api/etudiants/{id}`
- `POST /api/etudiants/{id}/notes` (corps : `{"valeur": 14, "coefficient": 2}`)
- `GET /api/etudiants/{id}/moyenne`
- `GET /api/etudiants/{id}/note-finale`

Le lien entre les deux services se fait par le **CNE** : note-service appelle `GET /api/absences/cne/{cne}/taux` sur `absence-service` (résolu par Eureka, pas d'adresse écrite en dur). Si le CNE est inconnu (404), T = 0.
