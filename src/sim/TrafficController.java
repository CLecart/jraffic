package sim;

import model.Direction;
import model.Lane;
import model.TrafficLight;

import java.util.Map;


/**
 * Contrôleur de feux tricolores : un seul feu vert à la fois, cyclage dans l'ordre horaire.
 * Ordre : NORD → EST → SUD → OUEST → (boucle).
 */
public class TrafficController {
    /** Ordre de passage des feux verts. */
    private final Direction[] order = new Direction[]{
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
    };
    /** Index courant dans l'ordre de passage. */
    private int idx = 0;
    /** Timestamp du début de la phase courante (ms). */
    private long phaseStartMs = System.currentTimeMillis();
    /** Durée du feu vert pour chaque direction (ms). */
    private long greenMs = 3500;
    /** Référence vers les voies de circulation. */
    private final Map<Direction, Lane> lanes;

    /**
     * Construit un contrôleur de feux tricolores cyclique.
     * @param lanes Map des voies de circulation
     */
    public TrafficController(Map<Direction, Lane> lanes) {
        this.lanes = lanes;
        applyPhase();
    }

    /**
     * Met à jour l'état du contrôleur (changement de feu si nécessaire).
     * @param nowMs timestamp courant (ms)
     */
    public void update(long nowMs) {
        long elapsed = nowMs - phaseStartMs;
        boolean shouldSwitch = elapsed >= greenMs;
        if (shouldSwitch) {
            idx = (idx + 1) % order.length;
            phaseStartMs = nowMs;
            applyPhase();
        }
    }

    /**
     * Applique la phase courante : un seul feu vert, les autres au rouge.
     */
    private void applyPhase() {
        Direction greenDir = order[idx];
        for (Direction d : Direction.values()) {
            setLight(d, d == greenDir);
        }
    }

    /**
     * Modifie l'état du feu pour une direction donnée.
     * @param d direction concernée
     * @param green true pour vert, false pour rouge
     */
    private void setLight(Direction d, boolean green) {
        Lane lane = lanes.get(d);
        if (lane == null) return;
        lane.getLight().setState(green ? TrafficLight.State.GREEN : TrafficLight.State.RED);
    }
}
