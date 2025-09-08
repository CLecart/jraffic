package sim;

import java.util.Map;
import java.util.Random;

import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import model.Direction;
import model.Lane;
import model.Turn;
import model.Vehicle;
import util.Config;

/**
 * Gère le spawn des véhicules sur les différentes voies, via clavier ou aléatoirement.
 */
public class Spawner {
    /** Référence vers les voies de circulation. */
    private final Map<Direction, Lane> lanes;
    /** Générateur aléatoire pour la couleur et la direction. */
    private final Random rng = new Random();

    /**
     * Construit un spawner pour les véhicules.
     * @param lanes Map des voies de circulation
     */
    public Spawner(Map<Direction, Lane> lanes) {
        this.lanes = lanes;
    }

    /**
     * Gère l'appui sur une touche pour déclencher un spawn de véhicule.
     * @param code touche clavier pressée
     */
    public void handleKey(KeyCode code) {
        Direction dir = null;
        if (code == KeyCode.UP) dir = Direction.SOUTH;
        else if (code == KeyCode.DOWN) dir = Direction.NORTH;
        else if (code == KeyCode.LEFT) dir = Direction.EAST;
        else if (code == KeyCode.RIGHT) dir = Direction.WEST;
        else if (code == KeyCode.R) dir = Direction.values()[rng.nextInt(4)];
        else return;
        spawnIfPossible(dir);
    }

    /**
     * Détermine le type de virage à partir de la couleur du véhicule.
     * @param color couleur du véhicule
     * @return type de virage
     */
    private Turn turnFromColor(Color color) {
        if (color.equals(Config.COLOR_LEFT)) return Turn.LEFT;
        else if (color.equals(Config.COLOR_RIGHT)) return Turn.RIGHT;
        else return Turn.STRAIGHT;
    }

    /**
     * Tire une couleur aléatoire pour le prochain véhicule à spawner.
     * @return couleur du véhicule
     */
    private Color randomColor() {
        int v = rng.nextInt(3);
        switch (v) {
            case 0: return Config.COLOR_LEFT;
            case 1: return Config.COLOR_RIGHT;
            default: return Config.COLOR_STRAIGHT;
        }
    }

    /**
     * Vérifie si un spawn est possible sur la voie (distance de sécurité, cooldown).
     * @param lane voie concernée
     * @param nowMs timestamp courant (ms)
     * @return true si spawn possible, false sinon
     */
    private boolean canSpawn(Lane lane, long nowMs) {
        if (nowMs - lane.getLastSpawnMs() < Config.SPAWN_COOLDOWN_MS) return false;
        double sx = lane.getSpawnX();
        double sy = lane.getSpawnY();
        for (Vehicle v : lane.getVehicles()) {
            double dx = v.getX() - sx;
            double dy = v.getY() - sy;
            double dist = Math.hypot(dx, dy);
            if (dist < (Config.VEHICLE_LENGTH_PX + Config.SAFETY_GAP_PX)) return false;
        }
        return true;
    }

    /**
     * Tente de spawner un véhicule sur la voie donnée si les conditions sont réunies.
     * @param dir direction d'approche
     */
    private void spawnIfPossible(Direction dir) {
        Lane lane = lanes.get(dir);
        if (lane == null) return;
        long now = System.currentTimeMillis();
        if (!canSpawn(lane, now)) return;
        Color color = randomColor();
        Turn turn = turnFromColor(color);
        Vehicle v = new Vehicle(dir, turn, lane.getSpawnX(), lane.getSpawnY(),
                Config.VEHICLE_SPEED_PX_PER_S, color);
        lane.getVehicles().add(v);
        lane.setLastSpawnMs(now);
    }
}
