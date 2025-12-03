package pathfinding;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

// dijkstra solver that expands nodes by the lowest g cost
public class DijkstraSolver extends GraphSearch {

    // runs dijkstra by expanding the cheapest frontier until the goal or exhaustion
    public SearchResult solve(Grid grid, Cell start, Cell goal) {
        return solve(grid, start, goal, null);
    }

    public SearchResult solve(Grid grid, Cell start, Cell goal, SearchListener listener) {
        PreparedInput prepared = prepare(grid, start, goal);
        if (prepared == null) {
            return invalidInputResult();
        }
        // frontier ordered by current path cost
        PriorityQueue<Cell> openSet = new PriorityQueue<>(Comparator.comparingDouble(Cell::getGCost));
        // visited set to avoid reprocessing cells
        Set<Cell> visited = new HashSet<>();
        Cell begin = prepared.start;
        Cell target = prepared.goal;

        begin.setGCost(0.0d);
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
                // compute tentative cost through current
                double tentative = current.getGCost() + neighbor.getCost();
                if (tentative < neighbor.getGCost()) {
                    neighbor.setGCost(tentative);
                    neighbor.setParent(current);
                    neighbor.setHCost(0.0d);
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
}
