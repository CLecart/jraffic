package app;

import javafx.fxml.FXML;
import javafx.scene.layout.Pane;

/**
 * Contrôleur FXML pour la vue de l'intersection.
 * Permet d'accéder au Pane principal pour l'affichage dynamique.
 */
public class RoadController {
    /** Pane de l'intersection, injecté depuis le FXML. */
    @FXML
    public Pane intersectionPane;
}
