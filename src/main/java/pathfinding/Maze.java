package pathfinding;

// wrapper that holds a grid plus its name start cell and goal cell
public class Maze {
    private final String name;
    private final Grid grid;
    private final Cell start;
    private final Cell goal;

    // create a maze container from grid start and goal
    public Maze(String name, Grid grid, Cell start, Cell goal) {
        if (grid == null || start == null || goal == null) {
            throw new IllegalArgumentException("Maze requires non-null grid, start, and goal");
        }
        this.name = name == null ? "Maze" : name;
        this.grid = grid;
        this.start = start;
        this.goal = goal;
    }

    // friendly name of the maze
    public String getName() {
        return name;
    }

    // grid structure for this maze
    public Grid getGrid() {
        return grid;
    }

    // starting cell
    public Cell getStart() {
        return start;
    }

    // goal cell
    public Cell getGoal() {
        return goal;
    }
}
