# AUDIT: Basics (Reboot)

This audit focuses on the simplified, beginner-friendly version of the project. Advanced topics (tilesets, grids, scaling systems, image assets) are out of scope.

- Model: Direction, Turn, Vehicle (square), Lane, TrafficLight (RED/GREEN)
- Simulation: fixed speed; safety gap; stop at red; right‑angle turns via axis-aligned waypoints
- Controller: one direction green at a time, cycling clockwise (N → E → S → W)
- Spawner: keyboard input; per‑lane cooldown; safe spawn distance
- Renderer: shapes only — roads as rectangles with lane separators, per‑lane stop lines; vehicles as squares; lights as circles placed aside (to the right of each lane)
- Config: plain pixel constants; easy knobs for sizes, speeds, cooldowns, colors

-----

# AUDIT: Concepts and Architecture

This document explains the key concepts, algorithms, and structure of the Jraffic project so an auditor can quickly navigate and assess the code.

## Core Concepts

- Intersection model
  - Two perpendicular roads with one incoming lane per compass direction: NORTH, SOUTH, EAST, WEST. Vehicles approach the center and either go straight, turn left, or turn right.
  - Lanes have fixed geometry: a spawn point and a short stop line drawn only on the concerned lane, just before the intersection.

- Vehicles
  - Each vehicle has: approach direction, chosen route (Turn: STRAIGHT/LEFT/RIGHT), position (x, y), constant speed, and a simple phase state.
  - Safety rule: vehicles maintain a minimum headway. If the preceding vehicle stops, followers stop to preserve a safety gap.
  - Rendering: squares with a fill color matching the selected route (visual aid for auditing).

- Traffic Lights
  - Two states only: RED and GREEN.
  - One light per incoming lane, placed off the road, to the right of the lane near its stop line.

- Traffic Controller
  - One-lane-at-a-time cycle to avoid conflicts: NORTH → EAST → SOUTH → WEST → repeat.
  - A fixed green duration per lane keeps logic simple for students.

- Spawning and Input
  - Arrow keys spawn a vehicle on the corresponding side with a random turn. A per-lane cooldown prevents spam. A spatial check ensures the spawn point isn’t too close to an existing car.

- Turning Behavior (Right Angles)
  - Vehicles traverse the intersection using axis-aligned waypoints. For LEFT/RIGHT turns, we insert a corner so motion consists of two straight legs with a 90° bend. This avoids diagonal sliding and keeps movement easy to audit.

## Package Structure

- app
  - Main: JavaFX Application. Initializes lanes, wires input, starts animation loop.

- model
  - Direction, Turn: enums.
  - TrafficLight: holds state RED/GREEN.
  - Lane: stop/spawn geometry, vehicle list, per-lane light and cooldown timestamp.
  - Vehicle: position and movement state (APPROACHING, IN_INTERSECTION, EXITING, DONE), speed, route, waypoints, color.

- sim
  - Simulation: per-frame update. Enforces safety gap and red-light stopping; transitions vehicles into the intersection; advances along waypoints; removes vehicles after exiting.
  - Spawner: keyboard input, random turn selection, cooldown, safe spawn checks.
  - TrafficController: clockwise single-direction green with a fixed duration.

- view
  - Renderer: draws road rectangles and lane separators (no line over the intersection gap); draws short per‑lane stop lines; renders vehicles (squares) and traffic lights (circles) placed to the right of each lane.

- util
  - Config: all tunable constants (window size, road width, stop‑line offset/thickness/length, lane length, vehicle size, safety gap, speed, spawn cooldown, colors). Also provides helpers for center points and lane centerlines.

## Algorithms and Rules

- Safety gap
  - Before the stop line: each following car checks the distance to its predecessor; if below vehicle_length + safety_gap, it stops.
  - At red light: the car stops before the stop line, using a buffer (half car length + gap).

- Signal sequence
  - Exactly one incoming lane has GREEN at any time; the active lane cycles clockwise in fixed intervals, ensuring no conflicts.

- Right-angle turning implementation
  - On entering the intersection, vehicles receive axis-aligned waypoints. Example (EAST → RIGHT to SOUTH): (cx, y) → (southbound_lane_x, y) → (southbound_lane_x, cy + far).

## Build & Run

- JDK 21+, Maven 3.8+
- Build: mvn -q clean install -U
- Run:   mvn -q javafx:run

## Auditing Checklist

- Vehicles:
  - Constant speed? Safety gap respected? Stop at red? No collisions when the light is green? Routes immutable after spawn?
- Lights and control:
  - Only RED/GREEN states used? Exactly one lane green at a time, cycling clockwise (N→E→S→W)?
- Rendering:
  - Lane separator lines drawn on each road but not across the intersection? Stop lines short and only on the concerned incoming lane, at the end of the road? Lights visible and placed to the right of each lane?
- Turning:
  - Turns are visibly right-angled (no diagonal glide through the intersection)?
- Input:
  - Per-lane cooldown prevents spawn spam? Safe distance at spawn enforced?

For historical context and the original project brief, see TIMELINE.md.
