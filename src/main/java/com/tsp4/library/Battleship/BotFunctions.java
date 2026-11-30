package com.tsp4.library.Battleship;

import java.util.ArrayList;
import java.util.Random;

public class BotFunctions {

    // 2D arrays for the boards and an ArrayList for the ships
    private static char[][] outgoingShots;
    private static char[][] incomingShots;
    private static ArrayList<Ship> ships = new ArrayList<>();
    private static ArrayList<Integer> availableCells = new ArrayList<>();
    private static int[] playerShips;

    private static final Random random = new Random();

    private static void initAvailableCells() {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                availableCells.add(i * 10 + j);
            }
        }

    }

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
        playerShips = new int[]{2, 3, 3, 4, 5};

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                incomingShots[i][j] = waterChar;
                outgoingShots[i][j] = waterChar;
            }
        }

        availableCells.clear();
        ships.clear();
        placeShips(shipChar);
        initAvailableCells();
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

        ships.add(ship);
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
     * sunk any of the bot's ships, and says the number of bot ships sunk. Returns null if the player
     * needs to choose a new firing position.
     */
    protected static BoardFunctions.Shot aiPlay(BoardFunctions.Shot incomingShot,
                                                char hitChar, char shipChar, char missChar, char waterChar) {

        int inRow = incomingShot.row();
        int inCol = incomingShot.col();
        boolean sunk = false;

        if (inRow > 9 || inRow < 0 || inCol > 9 || inCol < 0) return null;

        // Place a marker unless position already contains one
        if (incomingShots[inRow][inCol] == shipChar) incomingShots[inRow][inCol] = hitChar;
        else if (incomingShots[inRow][inCol] == missChar) return null;
        else if (incomingShots[inRow][inCol] == hitChar) return null;
        else incomingShots[inRow][inCol] = missChar;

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

        // Determines how many bot ships are sunk
        int sunkCounter = 0;
        for (Ship ship : ships) {
            if (ship.isSunk()) sunkCounter++;
        }

        // If board is full, returns null Shot
        // Tries to continue a hit chain, else picks a random cell
        if (availableCells.isEmpty()) return new BoardFunctions.Shot(-1, -1, false, sunkCounter);
        int cell = pickTarget(hitChar);
        if (cell == -1) cell = huntTarget();
        availableCells.remove(Integer.valueOf(cell));
        int row = cell / 10, col = cell % 10;

        return new BoardFunctions.Shot(row, col, sunk, sunkCounter);
    }

    /**
     * Calculates the longest chain for each available cell.
     * @param hitChar
     * @return
     */
    private static int pickTarget(char hitChar) {
        int best = -1, bestScore = 0;
        for (int cell : availableCells) {
            int r = cell / 10, c = cell % 10;
            int vert  = run(r, c, -1, 0, hitChar) + run(r, c, 1, 0, hitChar);
            int horiz = run(r, c, 0, -1, hitChar) + run(r, c, 0, 1, hitChar);
            int score = Math.max(vert, horiz);
            if (score > bestScore) { bestScore = score; best = cell; }
        }
        return best;   // -1 means no hits to follow up -> hunt mode
    }

    /**
     * Calculates the chain length.
     * @param r
     * @param c
     * @param dr
     * @param dc
     * @param hitChar
     * @return
     */
    private static int run(int r, int c, int dr, int dc, char hitChar) {
        int n = 0;
        for (int i = 1; i <= 5; i++) {
            int rr = r + dr * i, cc = c + dc * i;
            if (rr < 0 || rr > 9 || cc < 0 || cc > 9 || outgoingShots[rr][cc] != hitChar) break;
            n++;
        }
        return n;
    }

    /**
     * Finds every other available cell and chooses at random.
     * @return
     */
    private static int huntTarget() {
        int ship = 5;
        for (int size : playerShips) {
            if (size != 0 && size < ship) ship = size;
        }

        ArrayList<Integer> cells = new ArrayList<>();
        for (int cell : availableCells) {
            int row = cell / 10;
            int col = cell % 10;
            if ((row + col) % ship == 0) {
                cells.add(cell);
            }
        }

        if (cells.isEmpty()) return availableCells.get(random.nextInt(availableCells.size()));
        else return cells.get(random.nextInt(cells.size()));
    }

    /**
     * Call this after every bot move so that the bot knows the result of its shot.
     * @param row
     * @param col
     * @param marker Either the hit or miss char.
     */
    protected static void reportMarker(int row, int col, char marker) {
        outgoingShots[row][col] = marker;
    }

    /**
     * Call this after the bot sinks a player ship.
     * @param cells An ArrayList of ints, each cell is: row * 10 + col.
     * @param sunkChar
     */
    protected static void reportSunk(ArrayList<Integer> cells, char sunkChar) {
        for (int cell : cells) {
            int row = cell / 10;
            int col = cell % 10;

            outgoingShots[row][col] = sunkChar;
        }

        for (int i = 0; i < playerShips.length; i++) {
            if (playerShips[i] == cells.size()) {
                playerShips[i] = 0;
                break;
            }
        }
    }
    
    /*
     * Returns true if specified location on bot board contains a hit marker
     */
    protected static boolean wasHit(int row, int col, char hitChar) {
        return incomingShots[row][col] == hitChar;
    }
    
    /*
     * Returns bot ships currently sunk
     */
    protected static int getNumShipsSunk() {
        int sunk = 0;
        for (Ship ship : ships) {
            if (ship.isSunk()) {
                sunk++;
            }
        }
        return sunk;
    }

    /**
     * A ship object that stores the rows, cols of it parts, the number of hits it has received, its length,
     * its direction (vert or horiz), its name, and whether it is sunk.
     */
    private static class Ship {
        private ArrayList<Integer> cells = new ArrayList<>();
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
            cells.add(row * 10 + col);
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
            if (!cells.contains(row * 10 + col)) return false;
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

    /**
     * Returns the status of every bot ship.
     */
    protected static ArrayList<String>getShipStatuses() {

        ArrayList<String> result =
                new ArrayList<>();

        for (Ship ship : ships) {

            if (ship.isSunk()) {

                result.add(
                        ship.getName()
                        + " (SUNK)");

            } else {

                result.add(
                        ship.getName());
            }
        }

        return result;
    }
    
    /**
     * Returns a list of ships that are still alive.
     */
    protected static ArrayList<String>getRemainingShips() {

        ArrayList<String> result =
                new ArrayList<>();

        for (Ship ship : ships) {

            if (!ship.isSunk()) {

                result.add(
                        ship.getName());
            }
        }

        return result;
    }
}
