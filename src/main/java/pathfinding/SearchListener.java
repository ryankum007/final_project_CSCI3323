package pathfinding;

import java.util.List;

// listener hook so callers can react to node expansion and final path creation
public interface SearchListener {

    // called when a node is expanded during search
    default void onNodeExpanded(Cell cell) {
    }

    // called when a path is found
    default void onPathFound(List<Cell> path) {
    }
}
