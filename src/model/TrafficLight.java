package model;

/**
 * Représente un feu tricolore simplifié (rouge/vert) pour une voie d'approche.
 */
public class TrafficLight {
    /**
     * États possibles du feu : rouge ou vert.
     */
    public enum State { RED, GREEN }

    /** État courant du feu. */
    private State state = State.RED;

    /**
     * Retourne l'état courant du feu.
     * @return état du feu (RED ou GREEN)
     */
    public State getState() { return state; }

    /**
     * Modifie l'état du feu.
     * @param state nouvel état (RED ou GREEN)
     */
    public void setState(State state) { this.state = state; }

    /**
     * Indique si le feu est vert.
     * @return true si vert, false sinon
     */
    public boolean isGreen() { return state == State.GREEN; }
}
