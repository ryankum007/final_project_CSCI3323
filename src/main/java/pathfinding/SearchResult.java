package pathfinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// immutable record of a solver run including path nodes expanded cost and success
public class SearchResult {
    private final List<Cell> path;
    private final int nodesExpanded;
    private final double totalCost;
    private final boolean success;

    // build a result with provided path stats and success flag
    public SearchResult(List<Cell> path, int nodesExpanded, double totalCost, boolean success) {
        if (path == null) {
            this.path = Collections.emptyList();
        } else {
            this.path = Collections.unmodifiableList(new ArrayList<>(path));
        }
        this.nodesExpanded = nodesExpanded;
        this.totalCost = totalCost;
        this.success = success;
    }

    // factory for a failed search
    public static SearchResult failure(int nodesExpanded) {
        return new SearchResult(Collections.emptyList(), nodesExpanded, 0.0d, false);
    }

    // factory for invalid inputs
    public static SearchResult invalidInput() {
        return failure(0);
    }

    // factory for successful search
    public static SearchResult success(List<Cell> path, int nodesExpanded, double totalCost) {
        return new SearchResult(path, nodesExpanded, totalCost, true);
    }

    // immutable path returned by the solver
    public List<Cell> getPath() {
        return path;
    }

    // count of nodes expanded during search
    public int getNodesExpanded() {
        return nodesExpanded;
    }

    // total path cost
    public double getTotalCost() {
        return totalCost;
    }

    // true if a valid path was found
    public boolean isSuccess() {
        return success;
    }
}
