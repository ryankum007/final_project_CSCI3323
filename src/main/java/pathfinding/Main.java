package pathfinding;

import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

// command line entry point for picking mazes running solvers and launching viewers
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final List<Maze> BUILT_IN_MAZES = MazeLoader.builtInMazes();
    private static final AStarSolver A_STAR = new AStarSolver();
    private static final DijkstraSolver DIJKSTRA = new DijkstraSolver();

    // interactive console loop for choosing mazes and running solvers
    public static void main(String[] args) {
        if (BUILT_IN_MAZES.isEmpty()) {
            System.out.println("No mazes available.");
            return;
        }
        Maze currentMaze = BUILT_IN_MAZES.get(0);
        SearchResult lastResult = null;

        boolean running = true;
        while (running) {
            printMenu(currentMaze);
            int choice = promptForInt("Select option: ", -1);
            switch (choice) {
                case 1 -> {
                    Maze chosen = selectBuiltInMaze();
                    if (chosen != null) {
                        currentMaze = chosen;
                        lastResult = null;
                    }
                }
                case 2 -> {
                    Maze loaded = loadMazeFromFile();
                    if (loaded != null) {
                        currentMaze = loaded;
                        lastResult = null;
                    }
                }
                case 3 -> lastResult = runDijkstra(currentMaze);
                case 4 -> lastResult = runAStar(currentMaze, AStarSolver.Heuristic.MANHATTAN);
                case 5 -> lastResult = runAStar(currentMaze, AStarSolver.Heuristic.EUCLIDEAN);
                case 6 -> {
                    Set<Cell> pathCells = (lastResult != null && lastResult.isSuccess())
                            ? new HashSet<>(lastResult.getPath()) : Collections.emptySet();
                    printGrid(currentMaze.getGrid(), currentMaze.getStart(), currentMaze.getGoal(), pathCells);
                }
                case 7 -> MazeViewer.show(currentMaze, lastResult);
                case 8 -> {
                    SearchResult comparisonResult = compareAlgorithms(currentMaze);
                    if (comparisonResult != null) {
                        lastResult = comparisonResult;
                    }
                }
                case 9 -> AnimatedMazePlayer.openWindow();
                case 0 -> running = false;
                default -> System.out.println("Option not recognized, try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    // show available options to the user
    private static void printMenu(Maze maze) {
        System.out.println();
        System.out.println("=== Pathfinding Menu ===");
        System.out.println("Current maze: " + maze.getName());
        System.out.println(" 1) Choose built-in maze");
        System.out.println(" 2) Load maze from file");
        System.out.println(" 3) Run Dijkstra");
        System.out.println(" 4) Run A* (Manhattan)");
        System.out.println(" 5) Run A* (Euclidean)");
        System.out.println(" 6) Show grid in console");
        System.out.println(" 7) Open GUI viewer");
        System.out.println(" 8) Compare Dijkstra vs A* (Manhattan)");
        System.out.println(" 9) Watch animated random solver");
        System.out.println(" 0) Exit");
    }

    // let the user pick a built in maze by number
    private static Maze selectBuiltInMaze() {
        System.out.println("Available mazes:");
        for (int i = 0; i < BUILT_IN_MAZES.size(); i++) {
            System.out.printf(" %d) %s%n", i + 1, BUILT_IN_MAZES.get(i).getName());
        }
        int selection = promptForInt("Choose maze number: ", 1);
        if (selection < 1 || selection > BUILT_IN_MAZES.size()) {
            System.out.println("Invalid selection.");
            return null;
        }
        return BUILT_IN_MAZES.get(selection - 1);
    }

    // load a maze definition from a file path
    private static Maze loadMazeFromFile() {
        System.out.print("Enter maze file path: ");
        String line = SCANNER.nextLine().trim();
        if (line.isEmpty()) {
            System.out.println("No file path provided.");
            return null;
        }
        try {
            return MazeLoader.loadFromFile(Path.of(line));
        } catch (Exception e) {
            System.out.println("Failed to load maze: " + e.getMessage());
            return null;
        }
    }

    // run dijkstra on the current maze
    private static SearchResult runDijkstra(Maze maze) {
        System.out.println("Running Dijkstra on " + maze.getName() + "...");
        SearchResult result = DIJKSTRA.solve(maze.getGrid(), maze.getStart(), maze.getGoal());
        reportResult("Dijkstra", maze, result);
        return result;
    }

    // run a star with the selected heuristic
    private static SearchResult runAStar(Maze maze, AStarSolver.Heuristic heuristic) {
        System.out.println("Running A* (" + heuristic + ") on " + maze.getName() + "...");
        SearchResult result = A_STAR.solve(maze.getGrid(), maze.getStart(), maze.getGoal(), heuristic);
        reportResult("A*", maze, result);
        return result;
    }

    // compare dijkstra and a star timings and results
    private static SearchResult compareAlgorithms(Maze maze) {
        System.out.println("Comparing Dijkstra and A* (Manhattan) on " + maze.getName() + "...");
        long startTime = System.nanoTime();
        SearchResult dijkstra = DIJKSTRA.solve(maze.getGrid(), maze.getStart(), maze.getGoal());
        long dijkstraTime = System.nanoTime() - startTime;

        startTime = System.nanoTime();
        SearchResult aStar = A_STAR.solve(maze.getGrid(), maze.getStart(), maze.getGoal(),
                AStarSolver.Heuristic.MANHATTAN);
        long aStarTime = System.nanoTime() - startTime;

        printComparisonLine("Dijkstra", dijkstra, dijkstraTime);
        printComparisonLine("A* (Manhattan)", aStar, aStarTime);

        if (aStar.isSuccess()) {
            return aStar;
        }
        if (dijkstra.isSuccess()) {
            return dijkstra;
        }
        return null;
    }

    // print the outcome of a solver run with timing
    private static void printComparisonLine(String label, SearchResult result, long nanos) {
        double millis = nanos / 1_000_000.0;
        if (!result.isSuccess()) {
            System.out.printf("%s: failed after expanding %d nodes (%.3f ms)%n",
                    label, result.getNodesExpanded(), millis);
            return;
        }
        int steps = Math.max(result.getPath().size() - 1, 0);
        System.out.printf("%s: path length = %d, nodes expanded = %d, cost = %.2f, time = %.3f ms%n",
                label, steps, result.getNodesExpanded(), result.getTotalCost(), millis);
    }

    // display solver result details and show grid if needed
    private static void reportResult(String name, Maze maze, SearchResult result) {
        if (result.isSuccess()) {
            double totalCost = result.getTotalCost();
            int nodes = result.getNodesExpanded();
            int steps = Math.max(result.getPath().size() - 1, 0);
            System.out.printf("%s found a path of cost %.2f in %d steps after expanding %d nodes.%n",
                    name, totalCost, steps, nodes);
            printGrid(maze.getGrid(), maze.getStart(), maze.getGoal(), new HashSet<>(result.getPath()));
        } else if (result.getNodesExpanded() == 0) {
            System.out.println("Invalid maze data: ensure start and goal exist and are walkable.");
        } else {
            System.out.printf("%s could not find a path after expanding %d nodes.%n",
                    name, result.getNodesExpanded());
            printGrid(maze.getGrid(), maze.getStart(), maze.getGoal(), Collections.emptySet());
        }
    }

    // render the grid with symbols for walls start goal and path
    public static void printGrid(Grid grid, Cell start, Cell goal, Set<Cell> path) {
        for (int r = 0; r < grid.getRows(); r++) {
            StringBuilder rowBuilder = new StringBuilder();
            for (int c = 0; c < grid.getCols(); c++) {
                Cell cell = grid.getCell(r, c);
                char symbol;
                if (cell.equals(start)) {
                    symbol = 'S';
                } else if (cell.equals(goal)) {
                    symbol = 'G';
                } else if (cell.isWall()) {
                    symbol = '#';
                } else if (path.contains(cell)) {
                    symbol = '*';
                } else {
                    symbol = '.';
                }
                rowBuilder.append(symbol);
            }
            System.out.println(rowBuilder);
        }
    }

    private static int promptForInt(String message, int defaultValue) {
        System.out.print(message);
        String line = SCANNER.nextLine().trim();
        if (line.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
