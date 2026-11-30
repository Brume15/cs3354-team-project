package edu.txst.project;

/**
 * Represents the 2D grid-based game board and tracks game state like coins.
 */
public class Board implements Cloneable {
    private final int COLUMNS = 10;
    private final int ROWS = 6;
    private Integer[][] grid;
    public StepCounter stepCounter;
    public int coins = 0;

    public Board() {
        this.grid = new Integer[ROWS][COLUMNS];
        // Pre-fill with 0 to prevent null pointer exceptions on malformed CSVs
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLUMNS; c++) {
                grid[r][c] = 0;
            }
        }
    }

    public void setStepCounter() {
        stepCounter = new StepCounter();
    }

    public void setCell(int row, int col, int value) {
        if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS) {
            grid[row][col] = value;
        }
    }

    public int getCell(int row, int col) {
        if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS) {
            return grid[row][col];
        }
        return -1;
    }

    @Override
    public Board clone() {
        Board copy = new Board();
        copy.setStepCounter();
        copy.coins = this.coins; // FIXED: Ensure coins are cloned
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLUMNS; c++) {
                copy.setCell(r, c, this.grid[r][c]);
            }
        }
        return copy;
    }
}
