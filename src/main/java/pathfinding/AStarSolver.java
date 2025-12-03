package pathfinding;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

// a star solver that guides search with manhattan or euclidean heuristics
public class AStarSolver extends GraphSearch {

    public enum Heuristic {
        MANHATTAN,
        EUCLIDEAN
    }

    // runs a star using the chosen heuristic to rank nodes by f cost
    public SearchResult solve(Grid grid, Cell start, Cell goal, Heuristic heuristic) {
        return solve(grid, start, goal, heuristic, null);
    }

    public SearchResult solve(Grid grid, Cell start, Cell goal, Heuristic heuristic, SearchListener listener) {
        PreparedInput prepared = prepare(grid, start, goal);
        if (prepared == null) {
            return invalidInputResult();
        }
        Heuristic chosen = heuristic == null ? Heuristic.MANHATTAN : heuristic;
        // frontier ordered by total estimated cost then g cost
        PriorityQueue<Cell> openSet = new PriorityQueue<>(Comparator
                .comparingDouble(Cell::getFCost)
                .thenComparingDouble(Cell::getGCost));
        // visited set to avoid revisiting nodes
        Set<Cell> visited = new HashSet<>();
        Cell begin = prepared.start;
        Cell target = prepared.goal;

        begin.setGCost(0.0d);
        begin.setHCost(calculateHeuristic(begin, target, chosen));
        openSet.offer(begin);

        int nodesExpanded = 0;
        boolean success = false;

        while (!openSet.isEmpty()) {
            Cell current = openSet.poll();
            nodesExpanded++;
            notifyExpansion(listener, current);
            if (current.equals(target)) {
                success = true;
                target = current;
                break;
            }
            if (visited.contains(current)) {
                continue;
            }
            visited.add(current);

            for (Cell neighbor : prepared.grid.getNeighbors(current)) {
                if (neighbor.isWall() || visited.contains(neighbor)) {
                    continue;
                }
                // tentative g cost through current plus weight
                double tentative = current.getGCost() + neighbor.getCost();
                if (tentative < neighbor.getGCost()) {
                    neighbor.setGCost(tentative);
                    neighbor.setParent(current);
                    neighbor.setHCost(calculateHeuristic(neighbor, target, chosen));
                    openSet.offer(neighbor);
                }
            }
        }

        if (success) {
            List<Cell> path = reconstructPath(target);
            notifyPathFound(listener, path);
            return SearchResult.success(path, nodesExpanded, target.getGCost());
        }
        return SearchResult.failure(nodesExpanded);
    }

    // choose heuristic based on mode
    private double calculateHeuristic(Cell from, Cell to, Heuristic type) {
        if (type == Heuristic.EUCLIDEAN) {
            return euclidean(from, to);
        }
        return manhattan(from, to);
    }
}
