package com.tsp4.library.Battleship;

import java.io.File;
import java.util.ArrayList;

import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import tools.jackson.databind.JsonNode;

import static com.tsp4.jsontools.jsonReader;

public class GameLoop {

    private static final int[] SHIPS = {5, 4, 3, 3, 2};

    private static class PlayerShip {

        private ArrayList<Integer> cells =
                new ArrayList<>();

        private int hits;

        private final int length;

        PlayerShip(int length) {
            this.length = length;
        }

        boolean contains(int row, int col) {
            return cells.contains(row * 10 + col);
        }

        boolean hit() {
            hits++;
            return hits >= length;
        }

        boolean sunk() {
            return hits >= length;
        }

        ArrayList<Integer> getCells() {
            return cells;
        }
    }
    
    public static void main(String[] args) {

        try {

            File parentDir =
                    new File(Main.class.getResource(".").toURI());

            if (!parentDir.exists()) {
                throw new Exception("parentDir not found");
            }

            File configFile =
                    new File(parentDir, "config.json");

            JsonNode config = jsonReader(configFile);

            int cols = config.get("columns").asInt();
            int rows = config.get("rows").asInt();

            char waterChar = config.get("waterChar").asString().charAt(0);
            char shipChar = config.get("shipChar").asString().charAt(0);
            char hitChar = config.get("hitChar").asString().charAt(0);
            char missChar = config.get("missChar").asString().charAt(0);
            char cursorChar = config.get("cursorChar").asString().charAt(0);
            
            BoardFunctions.initSymbols(
                    waterChar,
                    shipChar,
                    hitChar,
                    missChar,
                    cursorChar);

            char[][] playerBoard =
                    BoardFunctions.initBoard(
                            cols,
                            rows,
                            waterChar);

            BotFunctions.aiInit(
                    cols,
                    rows,
                    waterChar,
                    shipChar);

            int cursorRow = 0;
            int cursorCol = 0;

            boolean horizontal = true;

            int currentShipIndex = 0;
            ArrayList<PlayerShip> playerShips = new ArrayList<>();
            
            try (Terminal terminal =
                         TerminalBuilder.builder()
                                 .system(true)
                                 .build()) {

                terminal.enterRawMode();

                while (currentShipIndex < SHIPS.length) {

                    int currentShipLength =
                            SHIPS[currentShipIndex];

                    char[][] displayBoard =
                            createDisplayBoard(
                                    playerBoard,
                                    cursorRow,
                                    cursorCol,
                                    cursorChar,
                                    currentShipLength,
                                    horizontal);

                    BoardFunctions.redraw(displayBoard);

                    System.out.println();

                    System.out.println(
                            "Place ship of length "
                                    + currentShipLength);

                    System.out.println(
                            "WASD = Move");

                    System.out.println(
                            "R = Rotate");

                    System.out.println(
                            "Space = Place");

                    System.out.println(
                            "Q = Quit");

                    int ch = terminal.reader().read();

                    if (ch == 'q' || ch == 'Q') {
                        break;
                    }

                    if (ch == 'r' || ch == 'R') {
                        horizontal = !horizontal;
                        continue;
                    }

                    if (ch == ' ') {

                        if (canPlaceShip(
                                playerBoard,
                                cursorRow,
                                cursorCol,
                                currentShipLength,
                                horizontal,
                                shipChar)) {

                        	PlayerShip ship =
                        	        placeShip(
                        	                playerBoard,
                        	                cursorRow,
                        	                cursorCol,
                        	                currentShipLength,
                        	                horizontal,
                        	                shipChar);

                        	playerShips.add(ship);

                        	currentShipIndex++;
                        }

                        continue;
                    }

                    switch (Character.toLowerCase((char) ch)) {

                    case 'w':
                        cursorRow =
                                Math.max(
                                        0,
                                        cursorRow - 1);
                        break;

                    case 's':
                        cursorRow =
                                Math.min(
                                        rows - 1,
                                        cursorRow + 1);
                        break;

                    case 'a':
                        cursorCol =
                                Math.max(
                                        0,
                                        cursorCol - 1);
                        break;

                    case 'd':
                        cursorCol =
                                Math.min(
                                        cols - 1,
                                        cursorCol + 1);
                        break;
                    }
                }

                if (currentShipIndex == SHIPS.length) {

                    char[][] targetBoard =
                            BoardFunctions.initBoard(
                                    cols,
                                    rows,
                                    waterChar);

                    runGame(
                            terminal,
                            playerBoard,
                            targetBoard,
                            playerShips,
                            waterChar,
                            shipChar,
                            hitChar,
                            missChar,
                            cursorChar);
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static char[][] createDisplayBoard(
            char[][] board,
            int cursorRow,
            int cursorCol,
            char cursorChar,
            int shipLength,
            boolean horizontal) {

        char[][] temp =
                new char[board.length][board[0].length];

        for (int r = 0; r < board.length; r++) {

            System.arraycopy(
                    board[r],
                    0,
                    temp[r],
                    0,
                    board[r].length);
        }

        for (int i = 0; i < shipLength; i++) {

            int row =
                    horizontal
                            ? cursorRow
                            : cursorRow + i;

            int col =
                    horizontal
                            ? cursorCol + i
                            : cursorCol;

            if (row >= board.length
                    || col >= board[0].length) {

                continue;
            }

            temp[row][col] = cursorChar;
        }

        return temp;
    }
    
    private static char[][] createTargetDisplay(
            char[][] board,
            int cursorRow,
            int cursorCol,
            char cursorChar) {

        char[][] temp =
                new char[board.length][board[0].length];

        for (int r = 0; r < board.length; r++) {

            System.arraycopy(
                    board[r],
                    0,
                    temp[r],
                    0,
                    board[r].length);
        }

        temp[cursorRow][cursorCol] =
                cursorChar;

        return temp;
    }
    
    private static void runGame(
            Terminal terminal,
            char[][] playerBoard,
            char[][] targetBoard,
            ArrayList<PlayerShip> playerShips,
            char waterChar,
            char shipChar,
            char hitChar,
            char missChar,
            char cursorChar)
            throws Exception {

        int cursorRow = 0;
        int cursorCol = 0;

        while (true) {

        	char[][] display =
        	        createTargetDisplay(
        	                targetBoard,
        	                cursorRow,
        	                cursorCol,
        	                cursorChar);

        	BoardFunctions.redrawDualBoards(
        	        playerBoard,
        	        display);

            System.out.println();

            System.out.println(
                    "Enemy Fleet");

            System.out.println(
                    "------------");

            for (String ship
                    : BotFunctions.getShipStatuses()) {

                System.out.println(ship);
            }

            System.out.println();
            System.out.println(
                    "WASD = Move");
            System.out.println(
                    "SPACE = Fire");
            System.out.println(
                    "Q = Quit");

            int ch =
                    terminal.reader().read();

            if (ch == 'q'
                    || ch == 'Q') {

                return;
            }

            switch (
                    Character.toLowerCase(
                            (char) ch)) {

            case 'w':
                cursorRow =
                        Math.max(
                                0,
                                cursorRow - 1);
                continue;

            case 's':
                cursorRow =
                		Math.min(
                		        targetBoard.length - 1,
                		        cursorRow + 1);
                continue;

            case 'a':
                cursorCol =
                        Math.max(
                                0,
                                cursorCol - 1);
                continue;

            case 'd':
                cursorCol =
                		Math.min(
                		        targetBoard[0].length - 1,
                		        cursorCol + 1);
                continue;
            }

            if (ch != ' ') {
                continue;
            }

            if (targetBoard[cursorRow][cursorCol]
                    == hitChar
                    || targetBoard[cursorRow][cursorCol]
                    == missChar) {

                continue;
            }

            BoardFunctions.Shot result =
                    BotFunctions.aiPlay(
                            new BoardFunctions.Shot(
                                    cursorRow,
                                    cursorCol,
                                    false,
                                    0),
                            hitChar,
                            shipChar,
                            missChar,
                            waterChar);

            if (result == null) {
                continue;
            }

            if (BotFunctions.wasHit(
                    cursorRow,
                    cursorCol,
                    hitChar)) {

                targetBoard[cursorRow][cursorCol] =
                        hitChar;

            } else {

                targetBoard[cursorRow][cursorCol] =
                        missChar;
            }

            if (BotFunctions.getNumShipsSunk()
                    == SHIPS.length) {

            	BoardFunctions.redrawDualBoards(
            	        playerBoard,
            	        targetBoard);

                System.out.println();
                System.out.println(
                        "YOU WIN!");

                return;
            }

            int botRow = result.row();
            int botCol = result.col();

            if (botRow < 0
                    || botCol < 0) {

                return;
            }

            char marker;

            if (playerBoard[botRow][botCol]
                    == shipChar) {

                playerBoard[botRow][botCol] =
                        hitChar;

                marker = hitChar;

            } else {

                if (playerBoard[botRow][botCol]
                        == waterChar) {

                    playerBoard[botRow][botCol] =
                            missChar;
                }

                marker = missChar;
            }

            BotFunctions.reportMarker(
                    botRow,
                    botCol,
                    marker);

            for (PlayerShip ship
                    : playerShips) {

                if (!ship.contains(
                        botRow,
                        botCol)) {

                    continue;
                }

                boolean sunk =
                        ship.hit();

                if (sunk) {

                    BotFunctions.reportSunk(
                            ship.getCells(),
                            '!');
                }

                break;
            }

            int sunkShips = 0;

            for (PlayerShip ship
                    : playerShips) {

                if (ship.sunk()) {
                    sunkShips++;
                }
            }

            if (sunkShips
                    == SHIPS.length) {

            	BoardFunctions.redrawDualBoards(
            	        playerBoard,
            	        targetBoard);

                System.out.println();
                System.out.println(
                        "BOT WINS!");

                return;
            }
        }
    }

    private static boolean canPlaceShip(
            char[][] board,
            int startRow,
            int startCol,
            int shipLength,
            boolean horizontal,
            char shipChar) {

        for (int i = 0; i < shipLength; i++) {

            int row =
                    horizontal
                            ? startRow
                            : startRow + i;

            int col =
                    horizontal
                            ? startCol + i
                            : startCol;

            if (row < 0
                    || row >= board.length
                    || col < 0
                    || col >= board[0].length) {

                return false;
            }

            if (board[row][col]
                    == shipChar) {

                return false;
            }
        }

        return true;
    }

    private static PlayerShip placeShip(
            char[][] board,
            int startRow,
            int startCol,
            int shipLength,
            boolean horizontal,
            char shipChar) {

        PlayerShip ship =
                new PlayerShip(shipLength);

        for (int i = 0; i < shipLength; i++) {

            int row =
                    horizontal
                            ? startRow
                            : startRow + i;

            int col =
                    horizontal
                            ? startCol + i
                            : startCol;

            board[row][col] = shipChar;

            ship.getCells().add(
                    row * 10 + col);
        }

        return ship;
    }
}