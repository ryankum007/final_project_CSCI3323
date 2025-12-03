package pathfinding;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

// simple swing viewer to render the maze and any solved path
public final class MazeViewer {

    private MazeViewer() {
    }

    // show a swing window with the maze and optional path
    public static void show(Maze maze, SearchResult result) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Pathfinding Viewer - " + maze.getName());
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.add(new MazePanel(maze, result));
            frame.pack();
            frame.setLocationByPlatform(true);
            frame.setVisible(true);
        });
    }

    // panel that renders the maze cells
    private static final class MazePanel extends JPanel {
        private static final int CELL_SIZE = 30;
        private final Maze maze;
        private final Set<Cell> pathCells;

        MazePanel(Maze maze, SearchResult result) {
            this.maze = maze;
            // capture solved path if present
            if (result != null && result.isSuccess()) {
                this.pathCells = new HashSet<>(result.getPath());
            } else {
                this.pathCells = Collections.emptySet();
            }
            int width = maze.getGrid().getCols() * CELL_SIZE;
            int height = maze.getGrid().getRows() * CELL_SIZE;
            setPreferredSize(new Dimension(width, height));
        }

        // draw the grid cells with colors for start goal walls and path
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Grid grid = maze.getGrid();
            for (int r = 0; r < grid.getRows(); r++) {
                for (int c = 0; c < grid.getCols(); c++) {
                    Cell cell = grid.getCell(r, c);
                    Color color = determineColor(cell);
                    g.setColor(color);
                    g.fillRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    g.setColor(Color.DARK_GRAY);
                    g.drawRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }
            }
        }

        // choose a color for each cell based on its role
        private Color determineColor(Cell cell) {
            if (cell.equals(maze.getStart())) {
                return new Color(0x4CAF50); // green
            }
            if (cell.equals(maze.getGoal())) {
                return new Color(0xE53935); // red
            }
            if (cell.isWall()) {
                return Color.DARK_GRAY;
            }
            if (pathCells.contains(cell)) {
                return new Color(0xFFEB3B); // yellow
            }
            return Color.WHITE;
        }
    }
}
