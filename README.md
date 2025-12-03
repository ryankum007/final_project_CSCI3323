# Grid Pathfinding Visualizer

My project visualizes how Dijkstra’s Algorithm and A* Search behave on grid-based mazes. It includes several pre-built mazes (Easy Walk, Spiral, Corridor Dash, Weighted River, Box Spiral, and more), accepts simple text mazes, compares solver metrics, and provides both static and animated visualizations.

## Problem Overview
- Movement is restricted to the four cardinal directions.
- Standard tiles cost 1 to traverse, while water tiles (`~`) cost 3. Path cost is therefore the sum of tile weights, and the number of steps equals `pathLength - 1`.
- Before each run, every cell resets its search metadata (`gCost`, `hCost`, and parent links) to prevent cross-run contamination.

## Algorithms
- **Dijkstra** explores nodes in order of increasing `gCost`. It is optimal but disregards the goal location.
- **A*** adds a heuristic to Dijkstra’s approach. The implementation offers both Manhattan and Euclidean heuristics, which remain admissible on the four-direction grid. Both produce optimal costs, with Manhattan typically expanding fewer nodes.

## Console Menu 
- `1` – cycle through bundled mazes (corridors, spirals, water-heavy layouts, etc.).
- `2` – load a custom text maze made of `S`, `G`, `.`, `#`, and `~`.
- `3/4/5` – run Dijkstra or A* with Manhattan/Euclidean heuristics. Each run reports steps, total cost, nodes expanded, and renders the path as ASCII.
- `6` – print the current maze without running a solver.
- `7` – open the Swing Maze Viewer for a static visualization.
- `8` – run Dijkstra and A* (Manhattan) back-to-back, reporting steps, cost, nodes expanded, and runtime for direct comparison.
- `9` – launch the animated random-maze viewer. It generates solvable mazes, animates node expansions, auto-resizes the window, and maintains a live per-algorithm summary.

