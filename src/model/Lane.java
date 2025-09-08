package model;

import util.Config;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente une voie d'approche de l'intersection (une direction).
 * Gère la position de spawn, la ligne d'arrêt, les véhicules et le feu associé.
 */
public class Lane {
    /** Direction d'approche de la voie. */
    private final Direction direction;
    /** Coordonnée X de la ligne d'arrêt. */
    private final double stopX;
    /** Coordonnée Y de la ligne d'arrêt. */
    private final double stopY;
    /** Coordonnée X du point de spawn. */
    private final double spawnX;
    /** Coordonnée Y du point de spawn. */
    private final double spawnY;
    /** Liste des véhicules présents sur la voie. */
    private final List<Vehicle> vehicles = new ArrayList<>();
    /** Feu tricolore associé à la voie. */
    private final TrafficLight light = new TrafficLight();
    /** Timestamp du dernier spawn de véhicule (ms). */
    private long lastSpawnMs = 0L;

    /**
     * Construit une voie d'approche.
     * @param direction direction d'entrée
     * @param stopX abscisse de la ligne d'arrêt
     * @param stopY ordonnée de la ligne d'arrêt
     * @param spawnX abscisse du point de spawn
     * @param spawnY ordonnée du point de spawn
     */
    public Lane(Direction direction, double stopX, double stopY, double spawnX, double spawnY) {
        this.direction = direction;
        this.stopX = stopX;
        this.stopY = stopY;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
    }

    /**
     * @return la direction d'approche de la voie
     */
    public Direction getDirection() { return direction; }
    /**
     * @return abscisse de la ligne d'arrêt
     */
    public double getStopX() { return stopX; }
    /**
     * @return ordonnée de la ligne d'arrêt
     */
    public double getStopY() { return stopY; }
    /**
     * @return abscisse du point de spawn
     */
    public double getSpawnX() { return spawnX; }
    /**
     * @return ordonnée du point de spawn
     */
    public double getSpawnY() { return spawnY; }
    /**
     * @return liste des véhicules présents sur la voie
     */
    public List<Vehicle> getVehicles() { return vehicles; }
    /**
     * @return feu tricolore associé à la voie
     */
    public TrafficLight getLight() { return light; }
    /**
     * @return capacité maximale de la voie (dépend de la config)
     */
    public int capacity() { return Config.capacity(); }
    /**
     * @return timestamp du dernier spawn de véhicule (ms)
     */
    public long getLastSpawnMs() { return lastSpawnMs; }
    /**
     * Met à jour le timestamp du dernier spawn de véhicule.
     * @param t nouveau timestamp (ms)
     */
    public void setLastSpawnMs(long t) { lastSpawnMs = t; }
}
