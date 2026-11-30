package edu.txst.project;

/**
 * Handles core game logic, player movement, win conditions, and interactions.
 */
public class GameEngine {
    private Board board;
    private int playerRow;
    private int playerCol;
    private int exitRow;
    private int exitCol;

    private static final int FLOOR = 0;
    private static final int WALL = 1;
    private static final int COIN = 2;
    private static final int TRAP = 4;
    private static final int TRAP_PENALTY = 3;
    private static final int EXIT = 5;
    private static final int PLAYER = 6;

    /**
     * Constructs a new GameEngine for the given board.
     * @param board the game board
     */
    public GameEngine(Board board) {
        this.board = board;
        findPlayer();
        findExit();
    }

    /**
     * Checks if the player has reached the exit.
     * @return true if player wins, false otherwise
     */
    public boolean playerWins() {
        return playerRow == exitRow && playerCol == exitCol;
    }

    private void findPlayer() {
        // FIXED: Loop up to 6 rows (board has 6 rows, indices 0-5)
        for (int r = 0; r < 6; r++) {
            for (int c = 0; c < 10; c++) {
                if (board.getCell(r, c) == PLAYER) {
                    playerRow = r;
                    playerCol = c;
                    return;
                }
            }
        }
    }

    private void findExit() {
        // FIXED: Loop up to 6 rows (board has 6 rows, indices 0-5)
        for (int r = 0; r < 6; r++) {
            for (int c = 0; c < 10; c++) {
                if (board.getCell(r, c) == EXIT) {
                    exitRow = r;
                    exitCol = c;
                    return;
                }
            }
        }
    }

    /**
     * Returns the step total, including trap penalties.
     * @return the number of steps recorded on the current board
     */
    public int getSteps() {
        return board.stepCounter.getSteps();
    }

    /**
     * Gets the current coin count.
     * @return number of coins collected
     */
    public int getCoins() {
        return board.coins;
    }

    /**
     * Attempts to move the player. A trap adds exactly three steps without
     * moving the player or removing the trap.
     * @param dRow Change in row (-1, 0, 1)
     * @param dCol Change in column (-1, 0, 1)
     */
    public void movePlayer(int dRow, int dCol) {
        int targetRow = playerRow + dRow;
        int targetCol = playerCol + dCol;
        int targetCell = board.getCell(targetRow, targetCol);

        // Block movement into walls or out of bounds
        if (targetCell == WALL || targetCell == -1) {
            return; 
        }

        // Trap logic: adds 3 steps and blocks movement
        if (targetCell == TRAP) {
            for (int i = 0; i < TRAP_PENALTY; i++) {
                board.stepCounter.increaseSteps();
            }
            return; 
        }

        // FIXED: Increment step counter on every valid move
        board.stepCounter.increaseSteps();

        // FIXED: Increment coin counter if moving onto a coin
        if (targetCell == COIN) {
            board.coins++;
        }

        // Execute the move
        board.setCell(playerRow, playerCol, FLOOR);
        playerRow = targetRow;
        playerCol = targetCol;
        board.setCell(playerRow, playerCol, PLAYER);
    }
}
