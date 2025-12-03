package pathfinding;

import java.util.Objects;

// cell data holding wall state movement costs and search metadata
public class Cell {
    private final int row;
    private final int col;
    private boolean wall;
    private double cost;
    private double gCost;
    private double hCost;
    private Cell parent;

    // basic cell with default walkable cost
    public Cell(int row, int col) {
        this(row, col, false, 1.0d);
    }

    // cell with explicit wall flag and movement cost
    public Cell(int row, int col, boolean wall, double cost) {
        this.row = row;
        this.col = col;
        this.wall = wall;
        this.cost = cost;
        this.gCost = Double.POSITIVE_INFINITY;
        this.hCost = 0.0d;
    }

    // row index in grid
    public int getRow() {
        return row;
    }

    // column index in grid
    public int getCol() {
        return col;
    }

    // true if this cell is blocked
    public boolean isWall() {
        return wall;
    }

    // toggle wall state
    public void setWall(boolean wall) {
        this.wall = wall;
    }

    // movement cost to enter this cell
    public double getCost() {
        return cost;
    }

    // set cost must be positive
    public void setCost(double cost) {
        if (cost <= 0) {
            throw new IllegalArgumentException("Cost must be positive");
        }
        this.cost = cost;
    }

    // distance from start accumulated
    public double getGCost() {
        return gCost;
    }

    // set distance from start
    public void setGCost(double gCost) {
        this.gCost = gCost;
    }

    // heuristic estimate to goal
    public double getHCost() {
        return hCost;
    }

    // set heuristic estimate
    public void setHCost(double hCost) {
        this.hCost = hCost;
    }

    // total estimated cost
    public double getFCost() {
        return gCost + hCost;
    }

    // parent in reconstructed path
    public Cell getParent() {
        return parent;
    }

    // set parent link
    public void setParent(Cell parent) {
        this.parent = parent;
    }

    // clear search data before running solver
    public void resetSearchMetadata() {
        gCost = Double.POSITIVE_INFINITY;
        hCost = 0.0d;
        parent = null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cell)) {
            return false;
        }
        Cell cell = (Cell) o;
        return row == cell.row && col == cell.col;
    }

    // hash based on coordinates so cells map correctly
    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    // debug friendly string
    @Override
    public String toString() {
        return "Cell{" + "row=" + row + ", col=" + col + '}';
    }
}
