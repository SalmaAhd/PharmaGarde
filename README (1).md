# PharmaGarde

Application Android de recherche de pharmacies de garde et de réservation de médicaments.
Projet : TP1 Développement Mobile, EMSI (Java, XML, SQLite).

Dépôt GitHub : https://github.com/SalmaAhd/PharmaGarde

## Équipe

- Ait Ahmiddouch Salma
- El Fatimi Hind
- Hibti Yassmine

## Fonctionnalités

- Inscription et connexion avec validation des saisies (email, mot de passe, téléphone, champs vides).
- Choix de la ville et affichage des pharmacies de garde.
- Chargement des pharmacies depuis une API REST (fichier JSON sur GitHub) dans un thread séparé, avec ProgressBar et gestion des erreurs réseau.
- Stockage local dans SQLite : les données restent affichées sans connexion.
- Géolocalisation : bouton « Pharmacies proches de moi », liste triée par distance, gestion de la permission.
- Bouton « Appeler la pharmacie » (Intent implicite ACTION_DIAL).
- BroadcastReceiver qui détecte la perte et le retour d'internet.
- Recherche d'un médicament, réservation (quantité de 1 à 20), consultation et annulation des réservations.
- Profil utilisateur et déconnexion avec confirmation.

## Installation

1. Cloner le dépôt ou télécharger le projet.
2. Ouvrir le dossier `PharmaGarde` dans Android Studio.
3. Faire File > Sync Project with Gradle Files.
4. Choisir la configuration `app` et un émulateur (Pixel 6), puis cliquer sur Run.
5. Ou installer directement l'APK : `apk/PharmaGarde.apk`.

## Compte de test

- Email : `demo@pharmagarde.ma`
- Mot de passe : `1234`

## Tests

- Tests unitaires : `app/src/test/java/com/example/pharmagarde/ValidationTest.java` (7 tests).
- Tableau de tests manuels : dossier `tests/`.

## Répartition du travail

| Membre | Fichiers / parties | À expliquer à la soutenance |
|--------|--------------------|-----------------------------|
| Ait Ahmiddouch Salma | LoginActivity, RegisterActivity, HomeActivity, ProfilActivity, Validation, ValidationTest, Outils, Session | Connexion, inscription, validation des saisies, tests JUnit, Toolbar et déconnexion |
| El Fatimi Hind | DatabaseHelper, Medicament, Reservation, SearchMedicamentActivity, ReservationActivity, MesReservationsActivity | Base SQLite, recherche de médicaments, réservation, modification et annulation |
| Hibti Yassmine | PharmaciesGardeActivity, PharmacieDetailActivity, Pharmacie, ApiClient, LocalisationHelper, ConnexionReceiver | Liste des pharmacies, API REST et thread, géolocalisation, bouton Appeler, BroadcastReceiver |

## Structure du projet

```
PharmaGarde/
├── app/src/main/java/com/example/pharmagarde/   (code Java)
├── app/src/main/res/                            (écrans XML, textes, thèmes)
├── app/src/test/                                (tests unitaires)
├── apk/PharmaGarde.apk                          (APK final)
├── tests/                                       (tableau de tests)
└── README.md
```
