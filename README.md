# Jraffic

Simulation d'un carrefour à feux tricolores en JavaFX

---

## Présentation

**Jraffic** est un projet étudiant minimaliste simulant un carrefour à 4 voies avec feux de circulation, réalisé en JavaFX. L'objectif est de modéliser le comportement de véhicules (sous forme de carrés colorés) traversant une intersection contrôlée par des feux, en utilisant uniquement des formes simples (rectangles, carrés, cercles).

---

## Schéma de l'intersection (double voie, sens de circulation)

```

                                       [N]

                                     ▼     ▲
                                     |     |
                                     |     |
                                     |     |
                                   (F.N)   |
                           <|--------+     +(F.E)----<|
                    [O]                                    [E]
                           |>---(F.O)+     + --------|>
                                     |   (F.S)
                                     |     |
                                     |     |
                                     ▼     ▲

                                       [S]


Chaque voie possède une direction : Une entrante et une sortante.
Les flèches indiquent le sens de circulation.
F.N, F.S, F.E, F.O = Feux placés à droite de chaque voie entrante.
```

---

## Diagramme de classes simplifié

```
+-------------------+
|      Main         |
+-------------------+
| - lanes           |
| - simulation      |
| - renderer        |
+-------------------+
        |
        v
+-------------------+
|   Simulation      |
+-------------------+
| - lanes           |
| - controller      |
+-------------------+
        |
        v
+-------------------+
| TrafficController |
+-------------------+
| - lanes           |
| - ordre feux      |
+-------------------+

+-------------------+
|      Lane         |
+-------------------+
| - direction       |
| - vehicles        |
| - light           |
+-------------------+
        |
        v
+-------------------+
|    Vehicle        |
+-------------------+
| - direction       |
| - turn            |
| - phase           |
| - color           |
+-------------------+

+-------------------+
|  Renderer         |
+-------------------+
| - lanes           |
| - vehicleNodes    |
+-------------------+
        |
        v
     (utilise)
        |
        v
+-------------------+
|    Vehicle        |
+-------------------+
```

---

## Fonctionnalités principales

- **Intersection à 4 voies** : chaque direction (NORD, SUD, EST, OUEST) possède une voie entrante.
- **Véhicules** : chaque véhicule a une direction d'approche, un itinéraire (tout droit, gauche, droite), une position, une vitesse constante et une couleur selon la trajectoire.
- **Feux de circulation** : un seul feu vert à la fois, cycle dans l'ordre horaire (NORD → EST → SUD → OUEST).
- **Gestion du trafic** : arrêt au feu rouge, respect d'une distance de sécurité, génération de véhicules contrôlée par le clavier.
- **Rendu graphique** : routes, lignes d'arrêt, séparateurs et véhicules dessinés avec des formes JavaFX.
- **Configuration facile** : tous les paramètres (dimensions, couleurs, vitesses, etc.) sont modifiables dans `util/Config.java`.

---

## Installation et exécution

### Prérequis

- **JDK 21+**
- **Maven 3.8+**

### Compilation

```bash
mvn clean install -U
```

### Lancement

```bash
mvn javafx:run
```

---

## Contrôles clavier

- **↑** : fait apparaître une voiture venant du Sud (vers le Nord)
- **↓** : fait apparaître une voiture venant du Nord (vers le Sud)
- **←** : fait apparaître une voiture venant de l'Est (vers l'Ouest)
- **→** : fait apparaître une voiture venant de l'Ouest (vers l'Est)
- **r** : fait apparaître une voiture d'une direction aléatoire
- **Échap** : quitte la simulation

---

## Règles de simulation

- Les voitures sont des sprites de couleur, leur trajectoire (tout droit/gauche/droite) est choisie à l'apparition et visible par la couleur.
- Un délai minimum entre deux apparitions sur une même voie évite le spam.
- Les véhicules s'arrêtent au feu rouge et respectent une distance de sécurité.
- Les feux n'ont que deux états : ROUGE ou VERT. Un seul feu vert à la fois, changement cyclique pour éviter les conflits.

---

## Personnalisation

Modifiez les paramètres dans `src/util/Config.java` :

- **Dimensions de la fenêtre** : `WINDOW_WIDTH`, `WINDOW_HEIGHT`
- **Route et voies** : `ROAD_WIDTH`, `LANE_LENGTH_PX`, `STOP_LINE_OFFSET_PX`, `STOP_LINE_THICKNESS_PX`, `STOP_LINE_LENGTH_SCALE`
- **Véhicules** : `VEHICLE_LENGTH_PX`, `VEHICLE_SPEED_PX_PER_S`, `SAFETY_GAP_PX`
- **Feux** : `LIGHT_RADIUS_PX`, `LIGHT_MARGIN_PX`
- **Dynamique** : `SPAWN_COOLDOWN_MS`, `TICK_RATE_FPS`
- **Couleurs** : `COLOR_STRAIGHT`, `COLOR_LEFT`, `COLOR_RIGHT`, `ROAD_COLOR`, `STOP_LINE_COLOR`, etc.

---

## Changer les couleurs

- **Véhicules** : la couleur dépend de la trajectoire (voir `Config.COLOR_STRAIGHT`, `Config.COLOR_LEFT`, `Config.COLOR_RIGHT`).
- **Route et lignes d'arrêt** : modifiez `Config.ROAD_COLOR` et `Config.STOP_LINE_COLOR`.

---

## Structure du projet

```
jraffic/
├── src/
│   ├── app/           # Main, contrôleur FXML, ressources graphiques
│   ├── model/         # Modèles : Direction, Lane, Vehicle, TrafficLight, Turn
│   ├── sim/           # Simulation, Spawner, TrafficController
│   ├── util/          # Configurations
│   └── view/          # Rendu graphique
├── pom.xml            # Configuration Maven
├── README.md          # Ce fichier
└── ...
```

---

## Auteurs

- Projet pédagogique, structure et code : [M.Soumare, J.Lasseny, C.Lecart]

---

## Licence

Ce projet est sous licence MIT. Voir le fichier `LICENSE` pour plus d'informations.
