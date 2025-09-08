package view;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import model.Direction;
import model.Lane;
import model.Vehicle;
import util.Config;

/**
 * Gère le rendu graphique des véhicules et des feux tricolores sur l'intersection.
 */
public class Renderer {
    /** Groupe contenant tous les nœuds graphiques des véhicules. */
    private final Group gVehicles = new Group();
    /** Référence vers les voies de circulation. */
    private final Map<Direction, Lane> lanes;
    /** Mapping entre chaque véhicule et son nœud graphique associé. */
    private final Map<Vehicle, Node> vehicleNodes = new HashMap<>();
    /** Mapping des feux tricolores par direction (tableau [rouge, vert]). */
    private final Map<Direction, Circle[]> lightNodes = new EnumMap<>(Direction.class);

    /**
     * Construit un Renderer et initialise les références graphiques.
     * @param root Pane racine où afficher les véhicules
     * @param lanes Map des voies de circulation
     */
    public Renderer(Pane root, Map<Direction, Lane> lanes) {
        this.lanes = lanes;
        root.getChildren().add(gVehicles);
        initializeTrafficLights(root);
    }

    /**
     * Initialise les références aux feux tricolores présents dans le FXML.
     * Tous les feux sont mis au rouge par défaut.
     * @param root Pane racine contenant les nœuds des feux
     */
    private void initializeTrafficLights(Pane root) {
        for (Node node : root.getChildren()) {
            if (node instanceof Circle) {
                Circle circle = (Circle) node;
                String id = circle.getId();
                if (id == null) continue;
                switch (id) {
                    case "upRed": lightNodes.put(Direction.NORTH, new Circle[]{circle, null}); break;
                    case "upGreen":
                        lightNodes.compute(Direction.NORTH, (k, v) -> v == null ? new Circle[]{null, circle} : new Circle[]{v[0], circle});
                        break;
                    case "rightRed": lightNodes.put(Direction.EAST, new Circle[]{circle, null}); break;
                    case "rightGreen":
                        lightNodes.compute(Direction.EAST, (k, v) -> v == null ? new Circle[]{null, circle} : new Circle[]{v[0], circle});
                        break;
                    case "leftRed": lightNodes.put(Direction.WEST, new Circle[]{circle, null}); break;
                    case "leftGreen":
                        lightNodes.compute(Direction.WEST, (k, v) -> v == null ? new Circle[]{null, circle} : new Circle[]{v[0], circle});
                        break;
                    case "downRed": lightNodes.put(Direction.SOUTH, new Circle[]{circle, null}); break;
                    case "downGreen":
                        lightNodes.compute(Direction.SOUTH, (k, v) -> v == null ? new Circle[]{null, circle} : new Circle[]{v[0], circle});
                        break;
                }
            }
        }
        // Met tous les feux au rouge par défaut (rouge visible, vert invisible)
        lightNodes.values().forEach(lights -> {
            if (lights[0] != null) lights[0].setVisible(true);
            if (lights[1] != null) lights[1].setVisible(false);
        });
    }

    /**
     * Met à jour l'affichage des feux et des véhicules selon l'état du modèle.
     */
    public void render() {
        // Synchronise l'état des feux tricolores
        lanes.forEach((dir, lane) -> {
            Circle[] lights = lightNodes.get(dir);
            if (lights != null && lights[0] != null && lights[1] != null) {
                boolean isGreen = lane.getLight().isGreen();
                lights[0].setVisible(!isGreen);
                lights[1].setVisible(isGreen);
            }
        });
        // Synchronise l'affichage des véhicules
        vehicleNodes.entrySet().removeIf(e -> {
            if (!lanes.get(e.getKey().getDirection()).getVehicles().contains(e.getKey())) {
                gVehicles.getChildren().remove(e.getValue());
                return true;
            }
            return false;
        });
        lanes.values().forEach(lane -> {
            for (Vehicle v : lane.getVehicles()) {
                Node node = vehicleNodes.get(v);
                Node newNode = createVehicleNode(v);
                if (node == null || !node.getClass().equals(newNode.getClass()) ||
                        (node instanceof ImageView && ((ImageView) node).getImage() != ((ImageView) newNode).getImage())) {
                    if (node != null) gVehicles.getChildren().remove(node);
                    vehicleNodes.put(v, newNode);
                    gVehicles.getChildren().add(newNode);
                    node = newNode;
                }
                // Met à jour la position du nœud graphique du véhicule
                if (node instanceof ImageView) {
                    ImageView iv = (ImageView) node;
                    iv.setX(v.getX() - Config.VEHICLE_LENGTH_PX / 2);
                    iv.setY(v.getY() - Config.VEHICLE_LENGTH_PX / 2);
                } else if (node instanceof Rectangle) {
                    Rectangle r = (Rectangle) node;
                    r.setWidth(Config.VEHICLE_LENGTH_PX);
                    r.setHeight(Config.VEHICLE_LENGTH_PX);
                    r.setFill(v.getColor());
                    r.setX(v.getX() - r.getWidth() / 2);
                    r.setY(v.getY() - r.getHeight() / 2);
                }
            }
        });
    }

    /**
     * Crée le nœud graphique (sprite ou rectangle) pour un véhicule donné.
     * @param v Véhicule à afficher
     * @return Node JavaFX représentant le véhicule
     */
    private Node createVehicleNode(Vehicle v) {
        String colorName;
        if (v.getColor().equals(Config.COLOR_LEFT)) colorName = "blue";
        else if (v.getColor().equals(Config.COLOR_RIGHT)) colorName = "yellow";
        else colorName = "green";
        String dirName = getSpriteDirection(v);
        String spritePath = String.format("/%s_car_%s.png", colorName, dirName);
        java.io.InputStream is = getClass().getResourceAsStream(spritePath);
        if (is != null) {
            Image img = new Image(is);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(Config.VEHICLE_LENGTH_PX);
            iv.setFitHeight(Config.VEHICLE_LENGTH_PX);
            iv.setX(v.getX() - Config.VEHICLE_LENGTH_PX / 2);
            iv.setY(v.getY() - Config.VEHICLE_LENGTH_PX / 2);
            return iv;
        } else {
            System.err.println("[Renderer] Sprite introuvable : " + spritePath);
            Rectangle r = new Rectangle(Config.VEHICLE_LENGTH_PX, Config.VEHICLE_LENGTH_PX, v.getColor());
            r.setX(v.getX() - Config.VEHICLE_LENGTH_PX / 2);
            r.setY(v.getY() - Config.VEHICLE_LENGTH_PX / 2);
            return r;
        }
    }

    /**
     * Détermine le suffixe de direction du sprite à utiliser pour un véhicule.
     * @param v Véhicule concerné
     * @return Suffixe de direction (nord, sud, est, ouest)
     */
    private String getSpriteDirection(Vehicle v) {
        Direction currentDirection = v.getDirection();
        // Pour les véhicules verts, retourne toujours la direction inversée
        if (v.getColor().equals(Config.COLOR_STRAIGHT)) {
            return invertDirection(currentDirection);
        }
        // Pour les véhicules bleus et jaunes, inverse la direction uniquement au départ (avant le premier virage)
        if (v.getWaypoints() != null && v.getWaypointIndex() == 0) {
            return invertDirection(currentDirection);
        }
        // Pendant un virage, utilise la direction calculée à partir des waypoints
        if (v.getWaypoints() != null && v.getWaypointIndex() > 0 && v.getWaypointIndex() < v.getWaypoints().size()) {
            double[] prev = v.getWaypoints().get(v.getWaypointIndex() - 1);
            double[] next = v.getWaypoints().get(v.getWaypointIndex());
            double dx = next[0] - prev[0];
            double dy = next[1] - prev[1];
            if (Math.abs(dx) > Math.abs(dy)) {
                currentDirection = dx > 0 ? Direction.EAST : Direction.WEST;
            } else {
                currentDirection = dy > 0 ? Direction.SOUTH : Direction.NORTH;
            }
        }
        // Pour les véhicules ayant terminé leur trajet, retourne la direction inversée
        if (v.getPhase() == Vehicle.Phase.DONE) {
            return invertDirection(currentDirection);
        }
        // Sinon, retourne la direction logique normale
        return directionToName(currentDirection);
    }

    /**
     * Retourne le nom logique de la direction (pour le nom du sprite).
     * @param dir Direction
     * @return Suffixe de direction (nord, sud, est, ouest)
     */
    private String directionToName(Direction dir) {
        switch (dir) {
            case NORTH: return "nord";
            case SOUTH: return "sud";
            case EAST:  return "est";
            case WEST:  return "ouest";
            default:    return "nord";
        }
    }

    /**
     * Retourne la direction opposée (pour inverser le sprite).
     * @param dir Direction
     * @return Suffixe de direction opposée
     */
    private String invertDirection(Direction dir) {
        switch (dir) {
            case NORTH: return "sud";
            case SOUTH: return "nord";
            case EAST:  return "ouest";
            case WEST:  return "est";
            default:    return "sud";
        }
    }
}