# Fiche de Révision - Audit Jraffic

> **Objectif** : Réviser tous les points clés du projet pour réussir l'audit en équipe.

---

## 1. Structure du projet

- **app/** : point d'entrée, contrôleur FXML
  - `Main.java` : lance l'appli, initialise la scène, la simulation, la boucle d'animation
  - `RoadController.java` : accès au Pane principal du FXML
- **model/** : modélisation métier
  - `Direction.java` : enum (NORD, SUD, EST, OUEST)
  - `Turn.java` : enum (STRAIGHT, LEFT, RIGHT)
  - `Lane.java` : une voie, sa géométrie, ses véhicules, son feu
  - `TrafficLight.java` : feu (état RED/GREEN)
  - `Vehicle.java` : véhicule (direction, turn, position, phase, couleur, waypoints)
- **sim/** : logique de simulation
  - `Simulation.java` : boucle d'évolution, gestion des phases, waypoints, sécurité
  - `Spawner.java` : gestion du spawn clavier, couleur, cooldown, sécurité
  - `TrafficController.java` : cycle des feux (un vert à la fois, horaire)
- **view/** : rendu graphique
  - `Renderer.java` : dessine routes, lignes, véhicules (sprites/carrés), feux (cercles)
- **util/** : configuration centralisée
  - `Config.java` : toutes les constantes (dimensions, couleurs, vitesses, etc.)

---

## 2. Concepts et règles clés

- **Intersection** : 4 voies, chaque direction a une voie entrante
- **Véhicules** : couleur = type de trajectoire (bleu=gauche, jaune=droite, vert=tout droit)
- **Feux** : un seul vert à la fois, cycle N → E → S → W
- **Sécurité** : distance minimale entre véhicules, arrêt au rouge
- **Spawn** : clavier (flèches/r), cooldown par voie, pas de spawn si trop proche d'une autre voiture
- **Waypoints** : virages à angle droit (jamais de diagonale), chaque virage = 2 segments droits
- **Rendu** : tout est carré/simple, pas de tileset ni d'image complexe
- **Config** : tout modifiable dans `Config.java`

---

## 3. Bonnes pratiques et conformité

- **Javadoc** : toutes les classes, méthodes et champs importants sont documentés
- **Pas de commentaires classiques** : tout est en Javadoc
- **Nommage clair** : classes, méthodes, variables explicites
- **Séparation des responsabilités** : chaque package a un rôle précis
- **Licence MIT** : projet open source, pas de risque légal
- **README & AUDIT** : à jour, clairs, conformes à la réalité du code

---

## 4. Questions types pour l'audit

- Expliquer le cycle des feux et la gestion des conflits
- Montrer comment la sécurité (distance, feu rouge) est assurée
- Justifier le choix des couleurs et leur lien avec la logique métier
- Démontrer la configuration facile (changer une constante dans `Config.java`)
- Montrer la structure du code et la séparation des packages
- Expliquer le fonctionnement du spawn et la gestion du clavier
- Montrer la simplicité du rendu (formes, pas d'images complexes)

---
