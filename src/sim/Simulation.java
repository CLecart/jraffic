package sim;

import java.util.List;
import java.util.Map;

import model.Direction;
import model.Lane;
import model.TrafficLight;
import model.Turn;
import model.Vehicle;
import util.Config;

/**
 * Gère la simulation de l'intersection : évolution des véhicules, gestion des feux, déplacements.
 */
public class Simulation {
    /** Référence vers les voies de circulation. */
    private final Map<Direction, Lane> lanes;
    /** Contrôleur des feux tricolores. */
    private final TrafficController controller;

    /**
     * Construit la simulation.
     * @param lanes Map des voies de circulation
     * @param controller contrôleur des feux
     */
    public Simulation(Map<Direction, Lane> lanes, TrafficController controller) {
        this.lanes = lanes;
        this.controller = controller;
    }

    /**
     * Fait avancer la simulation d'un pas de temps.
     * @param dtSec durée du pas de temps (en secondes)
     */
    public void tick(double dtSec) {
        long now = System.currentTimeMillis();
        controller.update(now);
        for (Lane lane : lanes.values()) {
            updateLane(lane, dtSec);
        }
        // Retire les véhicules ayant terminé leur trajet
        for (Lane lane : lanes.values()) {
            lane.getVehicles().removeIf(v -> v.getPhase() == Vehicle.Phase.DONE);
        }
    }

    /**
     * Met à jour l'état d'une voie (déplacement, entrée dans l'intersection, etc.).
     * @param lane voie à mettre à jour
     * @param dtSec pas de temps (s)
     */
    private void updateLane(Lane lane, double dtSec) {
        List<Vehicle> vs = lane.getVehicles();
        for (int i = 0; i < vs.size(); i++) {
            Vehicle v = vs.get(i);
            if (v.getPhase() == Vehicle.Phase.APPROACHING) {
                boolean mustStop = mustStopBeforeStopLine(lane, v, i == 0 ? null : vs.get(i-1));
                if (!mustStop) moveApproaching(lane, v, dtSec);
            } else if (v.getPhase() == Vehicle.Phase.IN_INTERSECTION || v.getPhase() == Vehicle.Phase.EXITING) {
                moveAlongWaypoints(v, dtSec);
            }
        }
    }

    /**
     * Détermine si un véhicule doit s'arrêter avant la ligne d'arrêt.
     * @param lane voie concernée
     * @param v véhicule concerné
     * @param prev véhicule précédent (ou null)
     * @return true si le véhicule doit s'arrêter, false sinon
     */
    private boolean mustStopBeforeStopLine(Lane lane, Vehicle v, Vehicle prev) {
        boolean red = lane.getLight().getState() == TrafficLight.State.RED;
        if (prev != null) {
            double dx = prev.getX() - v.getX();
            double dy = prev.getY() - v.getY();
            double gap = Math.hypot(dx, dy);
            if (gap < (Config.VEHICLE_LENGTH_PX + Config.SAFETY_GAP_PX)) return true;
        }
        double buffer = (Config.VEHICLE_LENGTH_PX / 2.0) + Config.SAFETY_GAP_PX;
        double distAxis;
        switch (lane.getDirection()) {
            case NORTH: distAxis = (lane.getStopY() - v.getY()) - buffer; break;
            case SOUTH: distAxis = (v.getY() - lane.getStopY()) - buffer; break;
            case EAST:  distAxis = (v.getX() - lane.getStopX()) - buffer; break;
            case WEST:  distAxis = (lane.getStopX() - v.getX()) - buffer; break;
            default: distAxis = 0;
        }
        if (red) return distAxis <= 0;
        if (distAxis <= 0) {
            enterIntersection(lane, v);
            return true;
        }
        return false;
    }

    /**
     * Fait avancer un véhicule approchant la ligne d'arrêt.
     * @param lane voie concernée
     * @param v véhicule
     * @param dtSec pas de temps (s)
     */
    private void moveApproaching(Lane lane, Vehicle v, double dtSec) {
        double step = v.getSpeed() * dtSec;
        switch (lane.getDirection()) {
            case NORTH: v.setY(v.getY() + step); break;
            case SOUTH: v.setY(v.getY() - step); break;
            case EAST:  v.setX(v.getX() - step); break;
            case WEST:  v.setX(v.getX() + step); break;
        }
        if (lane.getLight().isGreen()) {
            boolean crossed = false;
            switch (lane.getDirection()) {
                case NORTH: crossed = v.getY() >= lane.getStopY(); break;
                case SOUTH: crossed = v.getY() <= lane.getStopY(); break;
                case EAST:  crossed = v.getX() <= lane.getStopX(); break;
                case WEST:  crossed = v.getX() >= lane.getStopX(); break;
            }
            if (crossed) enterIntersection(lane, v);
        }
    }

    /**
     * Fait entrer un véhicule dans l'intersection et génère ses waypoints.
     * @param lane voie d'origine
     * @param v véhicule
     */
    private void enterIntersection(Lane lane, Vehicle v) {
        if (v.getPhase() != Vehicle.Phase.APPROACHING) return;
        v.setPhase(Vehicle.Phase.IN_INTERSECTION);
        v.clearWaypoints();
        Direction d = lane.getDirection();
        Turn t;
        // Forcer le Turn selon la couleur
        if (v.getColor().equals(Config.COLOR_LEFT)) t = Turn.LEFT;      // bleu → gauche
        else if (v.getColor().equals(Config.COLOR_RIGHT)) t = Turn.RIGHT; // jaune → droite
        else t = Turn.STRAIGHT;                                        // vert → tout droit
        double cx = Config.centerX();
        double cy = Config.centerY();
        double exitFar = Config.LANE_LENGTH_PX + Config.STOP_LINE_OFFSET_PX + 60;
        // coordonnées des voies horizontales/verticales
        double ns_x_southbound = Config.verticalSouthboundX();
        double ns_x_northbound = Config.verticalNorthboundX();
        double ew_y_westbound  = Config.horizontalWestboundY();
        double ew_y_eastbound  = Config.horizontalEastboundY();
        switch (d) {
            case NORTH:
                if (t == Turn.LEFT) {
                    v.getWaypoints().add(new double[]{v.getX(), ew_y_eastbound});
                    v.getWaypoints().add(new double[]{cx + exitFar, ew_y_eastbound});
                } else if (t == Turn.RIGHT) {
                    v.getWaypoints().add(new double[]{v.getX(), ew_y_westbound});
                    v.getWaypoints().add(new double[]{cx - exitFar, ew_y_westbound});
                } else {
                    v.getWaypoints().add(new double[]{v.getX(), cy + exitFar});
                }
                break;
            case SOUTH:
                if (t == Turn.LEFT) {
                    v.getWaypoints().add(new double[]{v.getX(), ew_y_westbound});
                    v.getWaypoints().add(new double[]{cx - exitFar, ew_y_westbound});
                } else if (t == Turn.RIGHT) {
                    v.getWaypoints().add(new double[]{v.getX(), ew_y_eastbound});
                    v.getWaypoints().add(new double[]{cx + exitFar, ew_y_eastbound});
                } else {
                    v.getWaypoints().add(new double[]{v.getX(), cy - exitFar});
                }
                break;
            case EAST:
                if (t == Turn.LEFT) {
                    v.getWaypoints().add(new double[]{ns_x_southbound, v.getY()});
                    v.getWaypoints().add(new double[]{ns_x_southbound, cy + exitFar});
                } else if (t == Turn.RIGHT) {
                    v.getWaypoints().add(new double[]{ns_x_northbound, v.getY()});
                    v.getWaypoints().add(new double[]{ns_x_northbound, cy - exitFar});
                } else {
                    v.getWaypoints().add(new double[]{cx - exitFar, v.getY()});
                }
                break;
            case WEST:
                if (t == Turn.LEFT) {
                    v.getWaypoints().add(new double[]{ns_x_northbound, v.getY()});
                    v.getWaypoints().add(new double[]{ns_x_northbound, cy - exitFar});
                } else if (t == Turn.RIGHT) {
                    v.getWaypoints().add(new double[]{ns_x_southbound, v.getY()});
                    v.getWaypoints().add(new double[]{ns_x_southbound, cy + exitFar});
                } else {
                    v.getWaypoints().add(new double[]{cx + exitFar, v.getY()});
                }
                break;
        }
    }

    /**
     * Fait avancer un véhicule le long de ses waypoints.
     * @param v véhicule
     * @param dtSec pas de temps (s)
     */
    private void moveAlongWaypoints(Vehicle v, double dtSec) {
        List<double[]> wps = v.getWaypoints();
        if (v.getWaypointIndex() >= wps.size()) {
            v.setPhase(Vehicle.Phase.DONE);
            return;
        }
        double[] target = wps.get(v.getWaypointIndex());
        double dx = target[0] - v.getX();
        double dy = target[1] - v.getY();
        double dist = Math.hypot(dx, dy);
        if (dist < 1.0) {
            v.setWaypointIndex(v.getWaypointIndex() + 1);
            if (v.getWaypointIndex() >= wps.size()) v.setPhase(Vehicle.Phase.DONE);
            return;
        }
        double step = v.getSpeed() * dtSec;
        v.setX(v.getX() + dx / dist * step);
        v.setY(v.getY() + dy / dist * step);
    }
}
