package edu.txst.project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;

/**
 * The main graphical user interface for the Maze game. 
 * Handles rendering, user input, and menu interactions.
 */
public class MazeGUI extends JFrame {
    private Board originalBoard;
    private Board currentBoard;
    private GameEngine engine;
    private GamePanel gamePanel;
    private InfoPanel infoPanel;
    private JMenuItem resetItem;
    private int stepCounter;

    /** Constructs the main GUI frame and initializes components. */
    public MazeGUI() {
        setTitle("16-Bit Maze");
        setSize(640, 480); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initMenu();
        infoPanel = new InfoPanel();
        gamePanel = new GamePanel();
        add(infoPanel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);

        // Handle Keyboard Input
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (engine == null) return;
                
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP -> engine.movePlayer(-1, 0);
                    case KeyEvent.VK_DOWN -> engine.movePlayer(1, 0);
                    case KeyEvent.VK_LEFT -> engine.movePlayer(0, -1);
                    case KeyEvent.VK_RIGHT -> engine.movePlayer(0, 1);
                }
                
                infoPanel.setInfoSteps(engine.getSteps());
                gamePanel.repaint();

                // Check for victory
                if (engine.playerWins()) {
                    int steps = engine.getSteps();
                    int coins = engine.getCoins();
                    int score = (steps * -1) + (coins * 5);
                    
                    JOptionPane.showMessageDialog(MazeGUI.this,
                            "Congratulations! You found the exit.\nYour score: " + score,
                            "Level Complete", JOptionPane.INFORMATION_MESSAGE);
                    engine = null;
                    resetItem.setEnabled(false);
                }
            }
        });
    }

    private void initMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");
        JMenuItem openItem = new JMenuItem("Open");
        resetItem = new JMenuItem("Reset");
        resetItem.setEnabled(false); 
        openItem.addActionListener(e -> openFile());
        resetItem.addActionListener(e -> resetGame());
        gameMenu.add(openItem);
        gameMenu.add(resetItem);
        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
    }

    private void openFile() {
        JFileChooser fileChooser = new JFileChooser(System.getProperty("user.dir"));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            CSVBoardLoader loader = new CSVBoardLoader();
            originalBoard = loader.load(selectedFile.getAbsolutePath());
            currentBoard = originalBoard.clone();
            engine = new GameEngine(currentBoard);
            infoPanel.setInfoSteps(engine.getSteps());
            resetItem.setEnabled(true);
            gamePanel.setBoard(currentBoard);
            gamePanel.repaint();
        }
    }

    private void resetGame() {
        if (originalBoard != null) {
            currentBoard = originalBoard.clone();
            engine = new GameEngine(currentBoard);
            infoPanel.setInfoSteps(engine.getSteps());
            gamePanel.setBoard(currentBoard);
            gamePanel.repaint();
        }
    }

    /**
     * Inner class for the information panel displaying steps and coins.
     */
    private class InfoPanel extends JPanel {
        private JLabel infoSteps;
        private JLabel infoCoins;

        /**
         * Constructs the InfoPanel and initializes the step and coin labels.
         */
        public InfoPanel() {
            this.setLayout(new FlowLayout());
            this.add(new JLabel("Steps: "));
            infoSteps = new JLabel("0");
            this.add(infoSteps);
            this.add(new JLabel("Coins: "));
            infoCoins = new JLabel("0");
            this.add(infoCoins);
        }

        /**
         * Updates the displayed step count.
         * @param remainingSteps the new step count to display
         */
        public void setInfoSteps(int remainingSteps) {
            this.infoSteps.setText(Integer.toString(remainingSteps));
        }

        /**
         * Retrieves the currently displayed step count.
         * @return the step count as an integer
         */
        public int getInfoSteps() {
            return Integer.parseInt(this.infoSteps.getText());
        }

        /**
         * Updates the displayed coin count.
         * @param infoCoins the new coin count to display
         */
        public void setInfoCoins(int infoCoins) {
            this.infoCoins.setText(Integer.toString(infoCoins));
        }

        /**
         * Retrieves the currently displayed coin count.
         * @return the coin count as an integer
         */
        public int getInfoCoins() {
            return Integer.parseInt(this.infoCoins.getText());
        }
    }

    /**
     * Inner class for custom rendering of the game board tiles.
     */
    private class GamePanel extends JPanel {
        private Board board;
        private final int TILE_SIZE = 64; 

        /**
         * Sets the board to be rendered by this panel.
         * @param board the game board
         */
        public void setBoard(Board board) {
            this.board = board;
        }

        /**
         * Paints the board tiles onto the panel.
         * @param g the graphics context
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (board == null) return;
            for (int r = 0; r < 6; r++) {
                for (int c = 0; c < 10; c++) {
                    int cell = board.getCell(r, c);
                    drawTile(g, cell, c * TILE_SIZE, r * TILE_SIZE);
                }
            }
        }

        /**
         * Draws a single tile at the specified coordinates based on its type.
         * @param g the graphics context
         * @param type the integer code representing the tile type
         * @param x the x-coordinate of the tile
         * @param y the y-coordinate of the tile
         */
        private void drawTile(Graphics g, int type, int x, int y) {
            switch (type) {
                case 0 -> g.setColor(Color.LIGHT_GRAY); // Floor
                case 1 -> g.setColor(Color.DARK_GRAY);  // Wall
                case 2 -> g.setColor(Color.YELLOW);     // Coin
                case 4 -> g.setColor(Color.RED);        // Trap: blocks movement and costs 3 steps
                case 5 -> g.setColor(Color.MAGENTA);    // Exit
                case 6 -> g.setColor(Color.BLUE);       // Player
                default -> g.setColor(Color.BLACK);
            }
            g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
            g.setColor(Color.WHITE);
            g.drawRect(x, y, TILE_SIZE, TILE_SIZE); // Grid lines
        }
    }

    /**
     * Main entry point for the application.
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MazeGUI().setVisible(true));
    }
}
