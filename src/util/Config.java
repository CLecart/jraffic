package util;

import javafx.scene.paint.Color;

/**
 * Classe utilitaire de configuration centralisée pour la simulation Jraffic.
 * Contient toutes les constantes de taille, couleur, dynamique et utilitaires de placement.
 */
public final class Config {
    private Config() {}

    /** Largeur de la fenêtre (px). */
    public static final int WINDOW_WIDTH = 800;
    /** Hauteur de la fenêtre (px). */
    public static final int WINDOW_HEIGHT = 800;

    /** Couleur de la route. */
    public static final Color ROAD_COLOR = Color.DARKGRAY;
    /** Couleur de la ligne d'arrêt. */
    public static final Color STOP_LINE_COLOR = Color.WHITE;
    /** Couleur des séparateurs de voie. */
    public static final Color LANE_SEPARATOR_COLOR = Color.WHITESMOKE;

    /** Rayon d'un feu tricolore (px). */
    public static final double LIGHT_RADIUS_PX = 8;
    /** Marge entre le feu et le bord de la route (px). */
    public static final double LIGHT_MARGIN_PX = 14;

    /** Largeur totale d'une route (px). */
    public static final double ROAD_WIDTH = 120;
    /** Longueur d'une voie (px, du stop à la zone de spawn). */
    public static final double LANE_LENGTH_PX = 400;
    /** Taille d'un véhicule (px, carré). */
    public static final double VEHICLE_LENGTH_PX = 40;
    /** Espace de sécurité entre véhicules (px). */
    public static final double SAFETY_GAP_PX = 20;

    /** Décalage du stop par rapport au centre (px). */
    public static final double STOP_LINE_OFFSET_PX = 63;
    /** Épaisseur de la ligne d'arrêt (px). */
    public static final double STOP_LINE_THICKNESS_PX = 6;
    /** Proportion de la largeur de voie couverte par la ligne d'arrêt. */
    public static final double STOP_LINE_LENGTH_SCALE = 0.9;

    /** Vitesse constante des véhicules (px/s). */
    public static final double VEHICLE_SPEED_PX_PER_S = 120;
    /** Fréquence cible de la simulation (FPS). */
    public static final double TICK_RATE_FPS = 60;

    /** Cooldown entre deux spawns sur une même voie (ms). */
    public static final long SPAWN_COOLDOWN_MS = 700;

    /** Couleur des véhicules allant tout droit. */
    public static final Color COLOR_STRAIGHT = Color.GREEN;
    /** Couleur des véhicules tournant à gauche. */
    public static final Color COLOR_LEFT = Color.BLUE;
    /** Couleur des véhicules tournant à droite. */
    public static final Color COLOR_RIGHT = Color.YELLOW;

    /**
     * Calcule la capacité maximale d'une voie (en nombre de véhicules).
     * @return capacité maximale
     */
    public static int capacity() {
        return (int)Math.floor(LANE_LENGTH_PX / (VEHICLE_LENGTH_PX + SAFETY_GAP_PX));
    }

    /**
     * @return abscisse du centre de la fenêtre
     */
    public static double centerX() { return WINDOW_WIDTH / 2.0; }
    /**
     * @return ordonnée du centre de la fenêtre
     */
    public static double centerY() { return WINDOW_HEIGHT / 2.0; }

    /**
     * @return abscisse de la voie sud (verticale, descendante)
     */
    public static double verticalSouthboundX() { return centerX() - ROAD_WIDTH/4.0; }
    /**
     * @return abscisse de la voie nord (verticale, montante)
     */
    public static double verticalNorthboundX() { return centerX() + ROAD_WIDTH/4.0; }
    /**
     * @return ordonnée de la voie est (horizontale, vers la droite)
     */
    public static double horizontalEastboundY() { return centerY() + ROAD_WIDTH/4.0; }
    /**
     * @return ordonnée de la voie ouest (horizontale, vers la gauche)
     */
    public static double horizontalWestboundY() { return centerY() - ROAD_WIDTH/4.0; }
}
