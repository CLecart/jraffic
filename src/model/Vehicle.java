package model;

import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente un véhicule circulant sur l'intersection.
 * Gère la direction, le type de virage, la position, la vitesse, la couleur et les waypoints.
 */
public class Vehicle {
    /** Phases de vie d'un véhicule dans le carrefour. */
    public enum Phase { APPROACHING, IN_INTERSECTION, EXITING, DONE }

    /** Direction d'approche du véhicule. */
    private Direction direction;
    /** Type de virage (gauche, droite, tout droit). */
    private Turn turn;
    /** Position X du véhicule. */
    private double x;
    /** Position Y du véhicule. */
    private double y;
    /** Vitesse du véhicule (pixels/seconde). */
    private double speed;
    /** Phase actuelle du véhicule. */
    private Phase phase = Phase.APPROACHING;
    /** Liste des waypoints à suivre (pour les virages). */
    private final List<double[]> waypoints = new ArrayList<>();
    /** Index du waypoint courant. */
    private int waypointIndex = 0;
    /** Couleur d'affichage du véhicule. */
    private Color color;

    /**
     * Construit un véhicule.
     * @param direction direction d'approche
     * @param turn type de virage
     * @param x position X initiale
     * @param y position Y initiale
     * @param speed vitesse initiale
     * @param color couleur d'affichage
     */
    public Vehicle(Direction direction, Turn turn, double x, double y, double speed, Color color) {
        this.direction = direction;
        this.turn = turn;
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.color = color;
    }

    /** @return direction d'approche du véhicule */
    public Direction getDirection() { return direction; }
    /** @return type de virage */
    public Turn getTurn() { return turn; }
    /** @return position X du véhicule */
    public double getX() { return x; }
    /** @return position Y du véhicule */
    public double getY() { return y; }
    /** Modifie la position X du véhicule. */
    public void setX(double x) { this.x = x; }
    /** Modifie la position Y du véhicule. */
    public void setY(double y) { this.y = y; }
    /** @return vitesse du véhicule */
    public double getSpeed() { return speed; }
    /** Modifie la vitesse du véhicule. */
    public void setSpeed(double speed) { this.speed = speed; }
    /** @return phase actuelle du véhicule */
    public Phase getPhase() { return phase; }
    /** Modifie la phase du véhicule. */
    public void setPhase(Phase phase) { this.phase = phase; }
    /** @return liste des waypoints à suivre */
    public List<double[]> getWaypoints() { return waypoints; }
    /** @return index du waypoint courant */
    public int getWaypointIndex() { return waypointIndex; }
    /** Modifie l'index du waypoint courant. */
    public void setWaypointIndex(int i) { this.waypointIndex = i; }
    /** @return couleur d'affichage du véhicule */
    public Color getColor() { return color; }

    /**
     * Réinitialise la liste des waypoints et l'index courant.
     */
    public void clearWaypoints() {
        waypoints.clear();
        waypointIndex = 0;
    }
}
