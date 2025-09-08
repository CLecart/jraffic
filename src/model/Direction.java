package model;

/**
 * Enumération des directions cardinales d'approche de l'intersection.
 * Chaque direction correspond au sens d'arrivée d'un véhicule vers le centre.
 */
public enum Direction {
    /** Arrivée depuis le nord (vers le sud, vers le centre). */
    NORTH,
    /** Arrivée depuis le sud (vers le nord, vers le centre). */
    SOUTH,
    /** Arrivée depuis l'est (vers l'ouest, vers le centre). */
    EAST,
    /** Arrivée depuis l'ouest (vers l'est, vers le centre). */
    WEST
}
