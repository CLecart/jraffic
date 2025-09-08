package app;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import model.Direction;
import model.Lane;
import sim.Spawner;
import sim.Simulation;
import sim.TrafficController;
import util.Config;
import view.Renderer;

import java.util.EnumMap;
import java.util.Map;

/**
 * Point d'entrée principal de l'application JavaFX Jraffic.
 * Initialise la scène, les contrôleurs, la simulation et la boucle d'animation.
 */
public class Main extends Application {

    /** Map des voies de circulation par direction. */
    private final Map<Direction, Lane> lanes = new EnumMap<>(Direction.class);

    /**
     * Méthode principale JavaFX : initialise la fenêtre, la scène et la simulation.
     * @param stage fenêtre principale
     */
    @Override
    public void start(Stage stage) {
        stage.setTitle("Jraffic - Shapes Only");
        javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/road.fxml"));
        javafx.scene.Parent root;
        RoadController roadController;
        try {
            root = loader.load();
            roadController = loader.getController();
        } catch (Exception e) {
            e.printStackTrace();
            root = new Pane();
            roadController = null;
        }
        Scene scene = new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);
        initLanes();
        TrafficController controller = new TrafficController(lanes);
        Simulation simulation = new Simulation(lanes, controller);
        // Utilise le Pane du FXML pour afficher les voitures
        Pane targetPane = (roadController != null && roadController.intersectionPane != null)
            ? roadController.intersectionPane : (root instanceof Pane ? (Pane) root : new Pane());
        Renderer renderer = new Renderer(targetPane, lanes);
        Spawner spawner = new Spawner(lanes);
        scene.setOnKeyPressed(e -> {
            KeyCode code = e.getCode();
            if (code == KeyCode.ESCAPE) {
                stage.close();
            } else {
                spawner.handleKey(code);
            }
        });
        stage.setScene(scene);
        stage.show();
        final long[] lastNs = {System.nanoTime()};
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                long prev = lastNs[0];
                lastNs[0] = now;
                double dtSec = (now - prev) / 1_000_000_000.0;
                if (dtSec <= 0 || dtSec > 0.1) dtSec = 1.0 / Config.TICK_RATE_FPS; // clamp
                simulation.tick(dtSec);
                renderer.render();
            }
        };
        timer.start();
    }

    /**
     * Initialise les voies de circulation (géométrie et directions).
     */
    private void initLanes() {
        double cx = Config.centerX();
        double cy = Config.centerY();
        double off = Config.STOP_LINE_OFFSET_PX;
        double L = Config.LANE_LENGTH_PX;
        // NORD (approche depuis le nord, descend)
        double nx = Config.verticalSouthboundX();
        lanes.put(Direction.NORTH, new Lane(Direction.NORTH,
                nx, cy - off,
                nx, cy - off - L));
        // SUD (approche depuis le sud, monte)
        double sx = Config.verticalNorthboundX();
        lanes.put(Direction.SOUTH, new Lane(Direction.SOUTH,
                sx, cy + off,
                sx, cy + off + L));
        // EST (approche depuis l'est, va à gauche)
        double ey = Config.horizontalWestboundY();
        lanes.put(Direction.EAST, new Lane(Direction.EAST,
                cx + off, ey,
                cx + off + L, ey));
        // OUEST (approche depuis l'ouest, va à droite)
        double wy = Config.horizontalEastboundY();
        lanes.put(Direction.WEST, new Lane(Direction.WEST,
                cx - off, wy,
                cx - off - L, wy));
    }

}
