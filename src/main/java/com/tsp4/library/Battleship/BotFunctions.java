package com.tsp4.library.Battleship;

import java.util.ArrayList;
import java.util.Random;

public class BotFunctions {

    // 2D arrays for the boards and an ArrayList for the ships
    private static char[][] outgoingShots;
    private static char[][] incomingShots;
    private static ArrayList<Ship> ships = new ArrayList<>();

    private static final Random random = new Random();

    /**
     * Creates the bot's outgoing shots board and incoming shots board. They live in this class for the game.
     * Should be no need to access them for the player.
     * @param cols
     * @param rows
     * @param waterChar
     * @param shipChar
     */
    protected static void aiInit(int cols, int rows, char waterChar, char shipChar) {
        incomingShots = new char[rows][cols];
        outgoingShots = new char[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                incomingShots[i][j] = waterChar;
                outgoingShots[i][j] = waterChar;
            }
        }

        placeShips(shipChar);
    }

    /**
     * For each ship, randomly place it horizontally or vertically
     * @param shipChar
     */
    private static void placeShips(char shipChar) {
        int[] ships = {5, 4, 3, 3, 2};
        String[] names = {"Carrier", "Battleship", "Cruiser", "Submarine", "Destroyer"};

        // Randomly chooses direction for next ship
        for (int i = 0; i < ships.length; i++) {
            int r = random.nextInt(2);

            if (r == 1) placeHorizontal(ships[i], names[i], shipChar);
            else placeVertical(ships[i], names[i],  shipChar);
        }
    }

    /**
     * Places ships horizontally on the board.
     * @param length
     * @param shipChar
     */
    private static void placeHorizontal(int length, String name, char shipChar) {
        int row;
        int col;
        boolean flag;

        // Inits a new ship
        Ship ship = new Ship(length, name, "horiz");

        do {
            // Chooses random position on board
            row = (int) (Math.random() * 100) % 10;
            col = (int) (Math.random() * 100) % 10;

            // Checks out of bounds violations, restart if so
            if ((col + length) > 10) {
                flag = true;
                continue;
            }

            // Checks if it intersects any ships, restart if so
            flag = false;
            for (int i = 0; i < length; i++) {
                if (incomingShots[row][col + i] == shipChar) {
                    flag = true;
                    break;
                }
            }
        } while (flag);

        // If selection all good, solidify it on the board and add coordinate to Ship object
        for (int i = 0; i < length; i++) {
            incomingShots[row][col + i] = shipChar;
            ship.addCoordinate(row, col + i);
        }

        ships.add(ship);
    }

    /**
     * Places ships vertically on the board.
     * @param length
     * @param shipChar
     */
    private static void placeVertical(int length, String name, char shipChar) {
        int row;
        int col;
        boolean flag;

        // Use placeHorizontal() for reference
        Ship ship = new Ship(length, name, "vert");

        do {
            row = (int) (Math.random() * 100) % 10;
            col = (int) (Math.random() * 100) % 10;

            if ((row + length) > 10) {
                flag = true;
                continue;
            }

            flag = false;
            for (int i = 0; i < length; i++) {
                if (incomingShots[row + i][col] == shipChar) {
                    flag = true;
                    break;
                }
            }
        } while (flag);

        for (int i = 0; i < length; i++) {
            incomingShots[row + i][col] = shipChar;
            ship.addCoordinate(row + i, col);
        }
    }

    /**
     * Prints incomingShots and outgoingShots for testing purposes.
     */
    protected static void printShipBoards() {

        // Print outgoing shots board
        for (int i = 0; i < 10; i++) {
            System.out.print(" ");
            for (int j = 0; j < 10; j++) {
                System.out.print(outgoingShots[i][j]);
                System.out.print(" ");
            }
            System.out.println();
        }

        System.out.println();

        // Print incoming shots board
        for (int i = 0; i < 10; i++) {
            System.out.print(" ");
            for (int j = 0; j < 10; j++) {
                System.out.print(incomingShots[i][j]);
                System.out.print(" ");
            }
            System.out.println();
        }

        System.out.flush();
    }

    /**
     * Front-end calls this to handle the bot's move. It takes in the player's shot and chooses the placement for its own.
     * @param incomingShot
     * @param hitChar
     * @param shipChar
     * @param missChar
     * @param waterChar
     * @return a Shot that gives the bot's row and col for its chosen firing position, says if the player's shot
     * sunk any of the bot's ships, and says if the player has sunk all of the bot's ships. Returns null if the player
     * needs to choose a new firing position.
     */
    protected static BoardFunctions.Shot aiPlay(BoardFunctions.Shot incomingShot,
                                                char hitChar, char shipChar, char missChar, char waterChar) {

        int inRow = incomingShot.row();
        int inCol = incomingShot.col();
        boolean sunk = false;

        // For each known ship, check if it contains the incoming shot location
        for (Ship ship : ships) {
            if (ship.contains(inRow, inCol)) {
                if (ship.isSunk()) {
                    return null;
                }
                sunk = ship.hit();
                break;
            }
        }

        // Place a marker unless position already contains one
        if (incomingShots[inRow][inCol] == shipChar) incomingShots[inRow][inCol] = hitChar;
        else if (incomingShots[inRow][inCol] == missChar) return null;
        else if (incomingShots[inRow][inCol] == hitChar) return null;
        else incomingShots[inRow][inCol] = missChar;

        // Inits bot's selected firing position
        int row = -1;
        int col = 0;

        // Outer while loop handles all firing position selection logic
        boolean flag = false;
        while (!flag) {

            // Selects random position as long as it is not a missChar or hitChar
            while (row == -1 || outgoingShots[row][col] == missChar || outgoingShots[row][col] == hitChar) {
                row = (int) (Math.random() * 100) % 10;
                col = (int) (Math.random() * 100) % 10;
            }

            // Determines if there is a hit chain
            int direction = BoardFunctions.checkDirection(outgoingShots, row, col, shipChar);

            // Moves firing position based on location of chain
            if (direction == 0) row = countHitsVertical(row, col, waterChar, missChar);
            else if (direction == 1) col = countHitsHorizontal(row, col, waterChar, missChar);

            // If everything valid, then solidify
            if (row >= 0 && row <= 9 && col >= 0 && col <= 9) flag = true;
        }

        // Determines how many bot ships are sunk
        int sunkCounter = 0;
        for (Ship ship : ships) {
            if (ship.isSunk()) sunkCounter++;
        }

        return new BoardFunctions.Shot(row, col, sunk, sunkCounter);
    }

    /**
     * Counts the string of hits vertically, in both directions.
     * @param row
     * @param col
     * @param waterChar
     * @param missChar
     * @return the updated row to continue the chain, or -1 if chain is invalid.
     */
    private static int countHitsVertical(int row, int col, char waterChar, char missChar) {

        // Counts upwards along hit chain until water detected
        for (int i = 0; i < 5; i++) {
            if (outgoingShots[row + i][col] == waterChar) return row + i;
            if (outgoingShots[row + i][col] == missChar) break;
        }

        // Counts downwards along hit chain until water detected
        for (int i = 0; i < 5; i++) {
            if (outgoingShots[row - i][col] == waterChar) return row - i;
            if (outgoingShots[row - i][col] == missChar) return -1;
        }

        return -1;
    }

    /**
     * Counts the string of hits horizontally, in both directions.
     * @param row
     * @param col
     * @param waterChar
     * @param missChar
     * @return the updated column to continue the chain, or -1 if chain is invalid.
     */
    private static int countHitsHorizontal(int row, int col, char waterChar, char missChar) {

        // Counts right along hit chain until water detected
        for (int i = 0; i < 5; i++) {
            if (outgoingShots[row][col + i] == waterChar) return col + i;
            if (outgoingShots[row][col + i] == missChar) break;
        }

        // Counts left along hit chain until water detected
        for (int i = 0; i < 5; i++) {
            if (outgoingShots[row][col - i] == waterChar) return col - i;
            if (outgoingShots[row][col - i] == missChar) return -1;
        }

        return -1;
    }

    /**
     * A ship object that stores the rows, cols of it parts, the number of hits it has received, its length,
     * its direction (vert or horiz), its name, and whether it is sunk.
     */
    private static class Ship {
        private ArrayList<Integer> rows = new ArrayList<>();
        private ArrayList<Integer> cols = new ArrayList<>();
        private int hits;
        private int length;
        private String direction;
        private String name;
        private boolean sunk = false;

        Ship (int length, String name, String direction) {
            this.length = length;
            this.name = name;
            this.direction = direction;
        }

        /**
         * Stores the row and col of its new piece.
         * @param row
         * @param col
         */
        public void addCoordinate(int row, int col) {
            rows.add(row);
            cols.add(col);
        }

        /**
         * Logs a new hit against it.
         * @return whether it is sunk.
         */
        public boolean hit() {
            hits++;

            if (hits >= length) sunk = true;
            return isSunk();
        }

        /**
         * Checks if the ship contains the given row and col.
         * @param row
         * @param col
         * @return whether it does.
         */
        public boolean contains(int row, int col) {
            if (!rows.contains(row)) return false;
            if (!cols.contains(col)) return false;
            return true;
        }

        /**
         * Sunk getter.
         * @return sunk.
         */
        public boolean isSunk() {
            return sunk;
        }

        /**
         * Direction getter.
         * @return direction.
         */
        public String getDirection() {
            return direction;
        }

        /**
         * Name getter.
         * @return get name.
         */
        public String getName() {
            return name;
        }
    }

}
