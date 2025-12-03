package pathfinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// base class that handles validation heuristics and path reconstruction for solvers
public abstract class GraphSearch {

    // validate grid inputs and normalize start and goal
    protected PreparedInput prepare(Grid grid, Cell start, Cell goal) {
        if (grid == null || start == null || goal == null) {
            return null;
        }
        if (!grid.inBounds(start.getRow(), start.getCol())
                || !grid.inBounds(goal.getRow(), goal.getCol())) {
            return null;
        }
        if (start.isWall() || goal.isWall()) {
            return null;
        }
        grid.resetSearchMetadata();
        Cell normalizedStart = grid.getCell(start.getRow(), start.getCol());
        Cell normalizedGoal = grid.getCell(goal.getRow(), goal.getCol());
        return new PreparedInput(grid, normalizedStart, normalizedGoal);
    }

    // rebuild path by following parents from goal back to start
    protected List<Cell> reconstructPath(Cell goal) {
        List<Cell> path = new ArrayList<>();
        Cell current = goal;
        while (current != null) {
            path.add(current);
            current = current.getParent();
        }
        Collections.reverse(path);
        return path;
    }

    // grid distance without diagonals
    protected double manhattan(Cell a, Cell b) {
        return Math.abs(a.getRow() - b.getRow()) + Math.abs(a.getCol() - b.getCol());
    }

    // straight line distance
    protected double euclidean(Cell a, Cell b) {
        double dx = a.getRow() - b.getRow();
        double dy = a.getCol() - b.getCol();
        return Math.sqrt(dx * dx + dy * dy);
    }

    // standard invalid input result
    protected SearchResult invalidInputResult() {
        return SearchResult.invalidInput();
    }

    // notify listeners when a node is expanded
    protected void notifyExpansion(SearchListener listener, Cell cell) {
        if (listener != null && cell != null) {
            listener.onNodeExpanded(cell);
        }
    }

    // notify listeners when a path is constructed
    protected void notifyPathFound(SearchListener listener, List<Cell> path) {
        if (listener != null && path != null) {
            listener.onPathFound(Collections.unmodifiableList(new ArrayList<>(path)));
        }
    }

    // holder for validated inputs
    protected static final class PreparedInput {
        final Grid grid;
        final Cell start;
        final Cell goal;

        PreparedInput(Grid grid, Cell start, Cell goal) {
            this.grid = grid;
            this.start = start;
            this.goal = goal;
        }
    }
}
