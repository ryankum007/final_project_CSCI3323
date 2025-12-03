package pathfinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// represents the 2d grid with bounds checks and neighbor lookups for solvers
public class Grid {
    private final int rows;
    private final int cols;
    private final Cell[][] cells;

    // create a grid of the given size and populate cells
    public Grid(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Grid dimensions must be positive");
        }
        this.rows = rows;
        this.cols = cols;
        this.cells = new Cell[rows][cols];
        initializeCells();
    }

    // allocate cell objects for each coordinate
    private void initializeCells() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c] = new Cell(r, c);
            }
        }
    }

    // number of rows
    public int getRows() {
        return rows;
    }

    // number of columns
    public int getCols() {
        return cols;
    }

    // retrieve cell at position or null if out of bounds
    public Cell getCell(int row, int col) {
        if (!inBounds(row, col)) {
            return null;
        }
        return cells[row][col];
    }

    // expose cell matrix for inspection
    public Cell[][] getCells() {
        return cells;
    }

    // check whether row and column are within grid
    public boolean inBounds(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    // get orthogonal neighbors for the given cell
    public List<Cell> getNeighbors(Cell cell) {
        if (cell == null) {
            return Collections.emptyList();
        }
        List<Cell> neighbors = new ArrayList<>(4);
        addNeighborIfValid(neighbors, cell.getRow() - 1, cell.getCol()); // up
        addNeighborIfValid(neighbors, cell.getRow() + 1, cell.getCol()); // down
        addNeighborIfValid(neighbors, cell.getRow(), cell.getCol() - 1); // left
        addNeighborIfValid(neighbors, cell.getRow(), cell.getCol() + 1); // right
        return neighbors;
    }

    // add a neighbor if the coordinates are valid
    private void addNeighborIfValid(List<Cell> neighbors, int row, int col) {
        if (inBounds(row, col)) {
            neighbors.add(cells[row][col]);
        }
    }

    // set wall flag for a cell if inside the grid
    public void setWall(int row, int col, boolean wall) {
        Cell cell = getCell(row, col);
        if (cell != null) {
            cell.setWall(wall);
        }
    }

    // set movement cost for a cell if inside the grid
    public void setCost(int row, int col, double cost) {
        Cell cell = getCell(row, col);
        if (cell != null) {
            cell.setCost(cost);
        }
    }

    // reset search metadata on all cells
    public void resetSearchMetadata() {
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                cell.resetSearchMetadata();
            }
        }
    }
}
