package com.tsp4.library.Battleship;

public class BoardFunctions {

    // constants to control colors
    private static final String RESET = "\u001B[0m";
    private static final String BLUE = "\u001B[34m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[96m";
    private static final String BRIGHT_RED = "\u001B[91m";

    protected record Shot(
            int row,
            int col,
            boolean sunk,
            int numSunk) {}

    // allows for characters in the config to change
    private static char waterChar;
    private static char shipChar;
    private static char hitChar;
    private static char missChar;
    private static char cursorChar;

    /**
     * Creates the Player's board
     */
    protected static char[][] initBoard(
            int cols,
            int rows,
            char waterChar) {

        char[][] b =
                new char[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                b[i][j] = waterChar;
            }
        }

        return b;
    }

    /**
     * Initializes board symbols from config.
     */
    protected static void initSymbols(
            char water,
            char ship,
            char hit,
            char miss,
            char cursor) {

        waterChar = water;
        shipChar = ship;
        hitChar = hit;
        missChar = miss;
        cursorChar = cursor;
    }

    /**
     * Prints a single board.
     */
    protected static void printBoard(
            char[][] b,
            int rows,
            int cols) {

        char[] letters =
                {'A','B','C','D','E','F','G','H','I','J'};

        System.out.print("  ");

        for (int i = 0; i < letters.length; i++) {
            System.out.print(letters[i]);
            System.out.print(" ");
        }

        System.out.println();

        for (int i = 0; i < rows; i++) {

            System.out.print(i + 1);

            if ((i + 1) < 10) {
                System.out.print(" ");
            }

            for (int j = 0; j < cols; j++) {

                char c = b[i][j];

                System.out.print(
                        colorize(c));

                System.out.print(" ");
            }

            System.out.println();
        }

        System.out.flush();
    }

    /**
     * Prints two boards side-by-side.
     */
    protected static void printDualBoards(
            char[][] left,
            char[][] right) {

        char[] letters =
                {'A','B','C','D','E','F','G','H','I','J'};

        System.out.println(
                "YOUR FLEET"
                + "                     "
                + "TARGET BOARD");

        System.out.println();

        //
        // headers
        //
        System.out.print("  ");

        for (char letter : letters) {
            System.out.print(letter + " ");
        }

        System.out.print("        ");

        System.out.print("  ");

        for (char letter : letters) {
            System.out.print(letter + " ");
        }

        System.out.println();

        int rows =
                Math.max(
                        left.length,
                        right.length);

        for (int row = 0; row < rows; row++) {

            //
            // LEFT BOARD
            //
            if (row < left.length) {

                System.out.print(row + 1);

                if (row + 1 < 10) {
                    System.out.print(" ");
                }

                for (int col = 0;
                     col < left[row].length;
                     col++) {

                    System.out.print(
                            colorize(
                                    left[row][col]));

                    System.out.print(" ");
                }
            }

            System.out.print("      ");

            //
            // RIGHT BOARD
            //
            if (row < right.length) {

                System.out.print(row + 1);

                if (row + 1 < 10) {
                    System.out.print(" ");
                }

                for (int col = 0;
                     col < right[row].length;
                     col++) {

                    System.out.print(
                            colorize(
                                    right[row][col]));

                    System.out.print(" ");
                }
            }

            System.out.println();
        }

        System.out.flush();
    }

    /**
     * Returns a colored version of the supplied character.
     */
    private static String colorize(char c) {

        if (c == waterChar) {
            return BLUE + c + RESET;
        }

        if (c == shipChar) {
            return GREEN + c + RESET;
        }

        if (c == hitChar) {
            return RED + c + RESET;
        }

        if (c == missChar) {
            return YELLOW + c + RESET;
        }

        if (c == cursorChar) {
            return CYAN + c + RESET;
        }

        if (c == '!') {
            return BRIGHT_RED + c + RESET;
        }

        return Character.toString(c);
    }

    /**
     * Method from the web to clear the console.
     */
    protected static void clearConsole() {

        try {

            // ANSI clear
            System.out.print("\033[H\033[2J");
            System.out.flush();

            String os =
                    System.getProperty(
                            "os.name")
                            .toLowerCase();

            if (os.contains("win")) {

                new ProcessBuilder(
                        "cmd",
                        "/c",
                        "cls")
                        .inheritIO()
                        .start()
                        .waitFor();

            } else {

                new ProcessBuilder(
                        "clear")
                        .inheritIO()
                        .start()
                        .waitFor();
            }

        } catch (Exception e) {

            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }

    /**
     * Redraws a single board.
     */
    protected static void redraw(
            char[][] b) {

        clearConsole();

        printBoard(
                b,
                b.length,
                b[0].length);
    }

    /**
     * Redraws two boards.
     */
    protected static void redrawDualBoards(
            char[][] left,
            char[][] right) {

        clearConsole();

        printDualBoards(
                left,
                right);
    }
}