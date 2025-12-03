package pathfinding;

import java.util.Random;

// builds random solvable mazes with adjustable wall density and optional weights
public class RandomMazeGenerator {
    private static final int MAX_ATTEMPTS = 50;
    private final Random random = new Random();
    private final DijkstraSolver validator = new DijkstraSolver();

    // repeatedly generate until a solvable maze is found
    public Maze generate(int rows, int cols, double wallProbability) {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            Maze maze = buildMaze("Random Maze", rows, cols, wallProbability);
            SearchResult result = validator.solve(maze.getGrid(), maze.getStart(), maze.getGoal());
            if (result.isSuccess()) {
                return maze;
            }
        }
        throw new IllegalStateException("Failed to generate a solvable maze after " + MAX_ATTEMPTS + " attempts");
    }

    // create a grid fill walls and weighted tiles at random
    private Maze buildMaze(String name, int rows, int cols, double wallProbability) {
        Grid grid = new Grid(rows, cols);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = grid.getCell(r, c);
                cell.setWall(false);
                cell.setCost(1.0d);
            }
        }
        Cell start = grid.getCell(0, 0);
        Cell goal = grid.getCell(rows - 1, cols - 1);
        start.setWall(false);
        goal.setWall(false);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = grid.getCell(r, c);
                if (cell.equals(start) || cell.equals(goal)) {
                    continue;
                }
                double roll = random.nextDouble();
                if (roll < wallProbability) {
                    cell.setWall(true);
                } else if (roll < wallProbability + 0.1) {
                    cell.setCost(3.0d); // water tile
                }
            }
        }
        return new Maze(name, grid, start, goal);
    }
}
