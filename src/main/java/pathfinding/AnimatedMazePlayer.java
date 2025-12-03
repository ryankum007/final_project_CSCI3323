package pathfinding;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.JTextArea;

// gui utility that builds random mazes animates solver expansions and shows metrics
public final class AnimatedMazePlayer {

    // available solver choices for the dropdown
    public enum AlgorithmChoice {
        DIJKSTRA("Dijkstra"),
        ASTAR_MANHATTAN("A* (Manhattan)"),
        ASTAR_EUCLIDEAN("A* (Euclidean)");

        private final String label;

        AlgorithmChoice(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    // helpers that build mazes and run solvers
    private final RandomMazeGenerator generator = new RandomMazeGenerator();
    private final DijkstraSolver dijkstra = new DijkstraSolver();
    private final AStarSolver aStar = new AStarSolver();

    // map picker to the runnable that executes it
    private final Map<AlgorithmChoice, Runnable> solvers = new EnumMap<>(AlgorithmChoice.class);
    private JFrame frame;
    private Maze currentMaze;
    private SearchResult currentResult;
    // track animation data for the panel
    private final List<Cell> expansionOrder = new ArrayList<>();
    private final AnimationPanel panel = new AnimationPanel();
    private final JTextArea summaryArea = new JTextArea(5, 60);

    private AnimatedMazePlayer() {
        solvers.put(AlgorithmChoice.DIJKSTRA, () ->
                currentResult = dijkstra.solve(currentMaze.getGrid(), currentMaze.getStart(), currentMaze.getGoal(), buildListener()));
        solvers.put(AlgorithmChoice.ASTAR_MANHATTAN, () ->
                currentResult = aStar.solve(currentMaze.getGrid(), currentMaze.getStart(), currentMaze.getGoal(),
                        AStarSolver.Heuristic.MANHATTAN, buildListener()));
        solvers.put(AlgorithmChoice.ASTAR_EUCLIDEAN, () ->
                currentResult = aStar.solve(currentMaze.getGrid(), currentMaze.getStart(), currentMaze.getGoal(),
                        AStarSolver.Heuristic.EUCLIDEAN, buildListener()));
    }

    // entry point for launching the swing window
    public static void openWindow() {
        SwingUtilities.invokeLater(() -> {
            AnimatedMazePlayer player = new AnimatedMazePlayer();
            player.show();
        });
    }

    // builds and shows the ui frame
    private void show() {
        frame = new JFrame("Random Maze Solver");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JComboBox<AlgorithmChoice> algorithmBox = new JComboBox<>(AlgorithmChoice.values());
        JButton regenerateButton = new JButton("Regenerate Maze");
        JButton rerunButton = new JButton("Replay");

        JPanel controls = new JPanel();
        controls.add(algorithmBox);
        controls.add(regenerateButton);
        controls.add(rerunButton);

        summaryArea.setEditable(false);
        summaryArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        summaryArea.setLineWrap(false);

        frame.add(controls, BorderLayout.NORTH);
        frame.add(panel, BorderLayout.CENTER);
        frame.add(summaryArea, BorderLayout.SOUTH);

        regenerateButton.addActionListener(e -> {
            generateMaze();
            runSolver((AlgorithmChoice) algorithmBox.getSelectedItem());
        });
        rerunButton.addActionListener((ActionEvent e) -> runSolver((AlgorithmChoice) algorithmBox.getSelectedItem()));
        algorithmBox.addActionListener(e -> runSolver((AlgorithmChoice) algorithmBox.getSelectedItem()));

        generateMaze();
        runSolver(AlgorithmChoice.ASTAR_MANHATTAN);

        frame.pack();
        frame.setLocationByPlatform(true);
        frame.setVisible(true);
    }

    // creates a new random maze and resets state
    private void generateMaze() {
        expansionOrder.clear();
        currentResult = null;
        currentMaze = generator.generate(20, 30, 0.25);
        panel.setMaze(currentMaze);
        if (frame != null) {
            frame.pack();
        }
        updateSummary();
    }

    // run the chosen solver and refresh animation data
    private void runSolver(AlgorithmChoice choice) {
        if (currentMaze == null) {
            return;
        }
        expansionOrder.clear();
        panel.resetAnimation();
        solvers.get(choice).run();
        panel.setPath(currentResult != null ? currentResult.getPath() : List.of());
        panel.setExpansions(new ArrayList<>(expansionOrder));
        panel.startAnimation();
        updateSummary();
    }

    // listener to capture node expansions and final path for animation
    private SearchListener buildListener() {
        return new SearchListener() {
            @Override
            public void onNodeExpanded(Cell cell) {
                expansionOrder.add(cell);
            }

            @Override
            public void onPathFound(List<Cell> path) {
                panel.setPath(path);
            }
        };
    }

    // rebuild text summary for all solvers
    private void updateSummary() {
        if (currentMaze == null) {
            summaryArea.setText("No maze generated.");
            return;
        }
        StringBuilder builder = new StringBuilder();
        builder.append("Maze: ").append(currentMaze.getGrid().getRows()).append("x")
                .append(currentMaze.getGrid().getCols()).append(System.lineSeparator());
        builder.append(summarize("Dijkstra", () -> dijkstra.solve(
                currentMaze.getGrid(), currentMaze.getStart(), currentMaze.getGoal())));
        builder.append(summarize("A* (Manhattan)", () -> aStar.solve(
                currentMaze.getGrid(), currentMaze.getStart(), currentMaze.getGoal(),
                AStarSolver.Heuristic.MANHATTAN)));
        builder.append(summarize("A* (Euclidean)", () -> aStar.solve(
                currentMaze.getGrid(), currentMaze.getStart(), currentMaze.getGoal(),
                AStarSolver.Heuristic.EUCLIDEAN)));
        summaryArea.setText(builder.toString());
    }

    // helper to time a solver run and format stats
    private String summarize(String label, SolverRun run) {
        long start = System.nanoTime();
        SearchResult result = run.run();
        double millis = (System.nanoTime() - start) / 1_000_000.0;
        if (!result.isSuccess()) {
            return String.format("%s: no path (expanded %d, %.3f ms)%n",
                    label, result.getNodesExpanded(), millis);
        }
        int steps = Math.max(result.getPath().size() - 1, 0);
        return String.format("%s: steps=%d cost=%.2f expanded=%d time=%.3f ms%n",
                label, steps, result.getTotalCost(), result.getNodesExpanded(), millis);
    }

    @FunctionalInterface
    private interface SolverRun {
        SearchResult run();
    }

    // panel that draws the maze expansions and path over time
    private static final class AnimationPanel extends JPanel {
        private static final int CELL_SIZE = 24;
        private Maze maze;
        private List<Cell> path = List.of();
        private List<Cell> expansions = List.of();
        private final Timer timer;
        private int expansionIndex;
        private int pathIndex;

        AnimationPanel() {
            timer = new Timer(40, e -> step());
        }

        // update maze reference and resize panel
        void setMaze(Maze maze) {
            this.maze = maze;
            if (maze != null) {
                int width = maze.getGrid().getCols() * CELL_SIZE;
                int height = maze.getGrid().getRows() * CELL_SIZE;
                setPreferredSize(new Dimension(width, height));
            }
            revalidate();
            repaint();
        }

        // store full solution path for animation
        void setPath(List<Cell> path) {
            this.path = path == null ? List.of() : new ArrayList<>(path);
            this.pathIndex = 0;
        }

        // store expansion order for animation
        void setExpansions(List<Cell> expansions) {
            this.expansions = expansions == null ? List.of() : expansions;
            this.expansionIndex = 0;
        }

        // clear animation progress and stop timer
        void resetAnimation() {
            this.expansionIndex = 0;
            this.pathIndex = 0;
            timer.stop();
        }

        // start or restart playback timer
        void startAnimation() {
            timer.restart();
        }

        // advance expansion or path step each tick
        private void step() {
            if (expansionIndex < expansions.size()) {
                expansionIndex++;
            } else if (pathIndex < path.size()) {
                pathIndex++;
            } else {
                timer.stop();
            }
            repaint();
        }

        // paint the maze grid with expansion and path overlays
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (maze == null) {
                return;
            }
            Grid grid = maze.getGrid();
            Set<Cell> expansionSet = expansions.subList(0, Math.min(expansionIndex, expansions.size())).stream()
                    .collect(Collectors.toSet());
            Set<Cell> pathSet = path.subList(0, Math.min(pathIndex, path.size())).stream()
                    .collect(Collectors.toSet());

            for (int r = 0; r < grid.getRows(); r++) {
                for (int c = 0; c < grid.getCols(); c++) {
                    Cell cell = grid.getCell(r, c);
                    g.setColor(colorForCell(cell, expansionSet, pathSet));
                    g.fillRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    g.setColor(Color.DARK_GRAY);
                    g.drawRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }
            }
        }

        // pick color for a cell based on state and animation progress
        private Color colorForCell(Cell cell, Set<Cell> expansionSet, Set<Cell> pathSet) {
            if (cell.equals(maze.getStart())) {
                return new Color(0x4CAF50);
            }
            if (cell.equals(maze.getGoal())) {
                return new Color(0xE53935);
            }
            if (pathSet.contains(cell)) {
                return new Color(0xFFD54F);
            }
            if (expansionSet.contains(cell)) {
                return new Color(0x64B5F6);
            }
            if (cell.isWall()) {
                return Color.DARK_GRAY;
            }
            if (cell.getCost() > 1.0d) {
                return new Color(0xB3E5FC);
            }
            return Color.WHITE;
        }
    }
}
