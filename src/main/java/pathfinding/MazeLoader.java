package pathfinding;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// loads built in mazes and parses maze definitions from text files
public final class MazeLoader {

    private MazeLoader() {
    }

    // list of predefined mazes for quick selection
    public static List<Maze> builtInMazes() {
        List<Maze> mazes = new ArrayList<>();
        mazes.add(fromCharRows("Easy Walk", new String[] {
                "##########",
                "#S.......#",
                "#.######.#",
                "#........#",
                "########G#"
        }));
        mazes.add(fromCharRows("Spiral", new String[] {
                "############",
                "#S......#..#",
                "#.#######.##",
                "#.#.....#..#",
                "#.#.###.#.##",
                "#...#...#G.#",
                "############"
        }));
        mazes.add(fromCharRows("Corridor Dash", new String[] {
                "###############",
                "#S....#......G#",
                "#####.#.#######",
                "#.....#.......#",
                "#.###########.#",
                "#.............#",
                "###############"
        }));
        mazes.add(fromCharRows("Weighted River", new String[] {
                "############",
                "#S...~~~~..#",
                "#.##.##.##.#",
                "#....~~....#",
                "###.####.###",
                "#..~~~~...G#",
                "############"
        }));
        mazes.add(fromCharRows("Box Spiral", new String[] {
                "###############",
                "#S##########..#",
                "#.#.......##.##",
                "#.#.#####.##..#",
                "#...#...#....##",
                "###.#.#.####..#",
                "#...#.#......##",
                "#.###.#########",
                "#.....#......G#",
                "###############"
        }));
        return mazes;
    }

    // load maze description from disk ignoring empty lines
    public static Maze loadFromFile(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        List<String> filtered = new ArrayList<>();
        for (String line : lines) {
            String trimmed = line.stripTrailing();
            if (!trimmed.isEmpty()) {
                filtered.add(trimmed);
            }
        }
        if (filtered.isEmpty()) {
            throw new IllegalArgumentException("Maze file is empty");
        }
        return fromCharRows(path.getFileName().toString(), filtered.toArray(new String[0]));
    }

    // construct a maze from an array of strings
    public static Maze fromCharRows(String name, String[] rows) {
        if (rows.length == 0) {
            throw new IllegalArgumentException("Maze definition must have at least one row");
        }
        int cols = rows[0].length();
        Grid grid = new Grid(rows.length, cols);
        Cell start = null;
        Cell goal = null;
        for (int r = 0; r < rows.length; r++) {
            // enforce equal width for all rows
            if (rows[r].length() != cols) {
                throw new IllegalArgumentException("Maze rows must all be the same length");
            }
            for (int c = 0; c < cols; c++) {
                char ch = rows[r].charAt(c);
                Cell cell = grid.getCell(r, c);
                // map characters to cell properties
                switch (ch) {
                    case '#':
                        cell.setWall(true);
                        break;
                    case '.':
                        cell.setWall(false);
                        cell.setCost(1.0d);
                        break;
                    case '~':
                        cell.setWall(false);
                        cell.setCost(3.0d);
                        break;
                    case 'S':
                        cell.setWall(false);
                        cell.setCost(1.0d);
                        start = cell;
                        break;
                    case 'G':
                        cell.setWall(false);
                        cell.setCost(1.0d);
                        goal = cell;
                        break;
                    default:
                        throw new IllegalArgumentException("Unsupported maze character: " + ch);
                }
            }
        }
        if (start == null || goal == null) {
            throw new IllegalArgumentException("Maze must define both a start (S) and goal (G)");
        }
        return new Maze(name, grid, start, goal);
    }
}
