package com.tsp4.library.Checkers;

import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.Reader;
import java.util.ArrayList;

public class GameLoop {

    private enum Mode {
        SELECT_PIECE,
        SELECT_MOVE
    }

    private static final String RESET = "\u001B[0m";

    private static final String EMPTY_COLOR = "\u001B[96m";
    private static final String PLAYER_COLOR = "\u001B[97m";
    private static final String BOT_COLOR = "\u001B[91m";

    private static final String CURSOR_COLOR = "\u001B[92m";
    private static final String MOVE_COLOR = "\u001B[93m";

    private final char[][] board;

    private Mode mode = Mode.SELECT_PIECE;

    private int cursorRow;
    private int cursorCol;

    private Piece selectedPiece;

    private ArrayList<ArrayList<Integer>> moveOptions =
            new ArrayList<>();

    private int moveIndex = 0;

    private boolean running = true;

    private final char emptyChar = '*';

    private final char playerChar = 'x';
    private final char playerKingChar = 'X';

    private final char botChar = 'o';
    private final char botKingChar = 'O';

    public GameLoop() {

        board = createStartingBoard();

        positionCursorOnFirstSelectablePiece();
    }

    public void start() throws Exception {

        Terminal terminal = TerminalBuilder.builder()
                .system(true)
                .build();

        terminal.enterRawMode();

        Reader reader = terminal.reader();

        while (running) {

            drawBoard();

            int key = reader.read();

            switch (mode) {

                case SELECT_PIECE ->
                        handlePieceSelection(key);

                case SELECT_MOVE ->
                        handleMoveSelection(key);
            }
        }

        terminal.close();
    }

    private void handlePieceSelection(int key) {

        switch (Character.toLowerCase(key)) {

            case 'w' -> moveCursorUp();

            case 's' -> moveCursorDown();

            case 'a' -> moveCursorLeft();

            case 'd' -> moveCursorRight();

            case ' ' -> selectPiece();

            case 'x' -> running = false;
        }
    }

    private void handleMoveSelection(int key) {

        switch (Character.toLowerCase(key)) {

            case 'a' -> previousMove();

            case 'd' -> nextMove();

            case 'z' -> cancelSelection();

            case ' ' -> commitMove();

            case 'x' -> running = false;
        }
    }

    private boolean pieceHasJump(int row, int col) {

        char piece = board[row][col];

        boolean king =
                piece == playerKingChar;

        Piece p =
                new Piece(
                        row * 10 + col,
                        board,
                        "player",
                        king,
                        piece,
                        botChar,
                        botKingChar,
                        emptyChar
                );

        for (ArrayList<Integer> seq :
                p.findJumpSequences()) {

            if (Math.abs(
                    seq.getFirst() / 10 - row
            ) == 2) {

                return true;
            }
        }

        return false;
    }

    private boolean playerMustJump() {

        for (int r = 0; r < 8; r++) {

            for (int c = 0; c < 8; c++) {

                if (!isPlayerPiece(r, c)) {
                    continue;
                }

                if (pieceHasJump(r, c)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean isSelectablePiece(
            int row,
            int col) {

        if (!isPlayerPiece(row, col)) {
            return false;
        }

        if (!playerMustJump()) {
            return true;
        }

        return pieceHasJump(row, col);
    }

    private boolean isPlayerPiece(
            int r,
            int c) {

        return board[r][c] == playerChar
                || board[r][c] == playerKingChar;
    }

    private boolean playerHasLegalMove() {

        for (int r = 0; r < 8; r++) {

            for (int c = 0; c < 8; c++) {

                if (!isPlayerPiece(r, c)) {
                    continue;
                }

                char piece = board[r][c];

                Piece p =
                        new Piece(
                                r * 10 + c,
                                board,
                                "player",
                                piece == playerKingChar,
                                piece,
                                botChar,
                                botKingChar,
                                emptyChar
                        );

                if (!p.findJumpSequences().isEmpty()) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean botHasLegalMove() {

        for (int r = 0; r < 8; r++) {

            for (int c = 0; c < 8; c++) {

                char piece = board[r][c];

                if (piece != botChar &&
                        piece != botKingChar) {
                    continue;
                }

                Piece p =
                        new Piece(
                                r * 10 + c,
                                board,
                                "bot",
                                piece == botKingChar,
                                piece,
                                playerChar,
                                playerKingChar,
                                emptyChar
                        );

                if (!p.findJumpSequences().isEmpty()) {
                    return true;
                }
            }
        }

        return false;
    }

    private void positionCursorOnFirstSelectablePiece() {

        for (int r = 0; r < 8; r++) {

            for (int c = 0; c < 8; c++) {

                if (isSelectablePiece(r, c)) {

                    cursorRow = r;
                    cursorCol = c;
                    return;
                }
            }
        }
    }

    private void moveCursorUp() {

        for (int row = cursorRow - 1;
             row >= 0;
             row--) {

            int bestCol = -1;

            int bestDistance =
                    Integer.MAX_VALUE;

            for (int col = 0;
                 col < 8;
                 col++) {

                if (!isSelectablePiece(
                        row,
                        col)) {
                    continue;
                }

                int distance =
                        Math.abs(
                                col - cursorCol);

                if (distance <
                        bestDistance) {

                    bestDistance =
                            distance;

                    bestCol = col;
                }
                else if (
                        distance ==
                                bestDistance &&
                                col < bestCol) {

                    bestCol = col;
                }
            }

            if (bestCol != -1) {

                cursorRow = row;
                cursorCol = bestCol;
                return;
            }
        }
    }

    private void moveCursorDown() {

        for (int row = cursorRow + 1;
             row < 8;
             row++) {

            int bestCol = -1;

            int bestDistance =
                    Integer.MAX_VALUE;

            for (int col = 0;
                 col < 8;
                 col++) {

                if (!isSelectablePiece(
                        row,
                        col)) {
                    continue;
                }

                int distance =
                        Math.abs(
                                col - cursorCol);

                if (distance <
                        bestDistance) {

                    bestDistance =
                            distance;

                    bestCol = col;
                }
                else if (
                        distance ==
                                bestDistance &&
                                col < bestCol) {

                    bestCol = col;
                }
            }

            if (bestCol != -1) {

                cursorRow = row;
                cursorCol = bestCol;
                return;
            }
        }
    }
    private void moveCursorLeft() {

        for (int c = cursorCol - 1;
             c >= 0;
             c--) {

            if (isSelectablePiece(
                    cursorRow,
                    c)) {

                cursorCol = c;
                return;
            }
        }
    }

    private void moveCursorRight() {

        for (int c = cursorCol + 1;
             c < 8;
             c++) {

            if (isSelectablePiece(
                    cursorRow,
                    c)) {

                cursorCol = c;
                return;
            }
        }
    }

    private void selectPiece() {

        if (!isSelectablePiece(
                cursorRow,
                cursorCol)) {
            return;
        }

        char piece =
                board[cursorRow][cursorCol];

        boolean king =
                piece == playerKingChar;

        selectedPiece =
                new Piece(
                        cursorRow * 10 + cursorCol,
                        board,
                        "player",
                        king,
                        piece,
                        botChar,
                        botKingChar,
                        emptyChar
                );

        moveOptions =
                selectedPiece.findJumpSequences();

        if (playerMustJump()) {

            moveOptions.removeIf(
                    seq ->
                            Math.abs(
                                    seq.getFirst() / 10
                                            - cursorRow
                            ) != 2
            );
        }

        if (moveOptions.isEmpty()) {

            selectedPiece = null;
            return;
        }

        moveIndex = 0;

        mode = Mode.SELECT_MOVE;
    }

    private void previousMove() {

        if (moveOptions.isEmpty()) {
            return;
        }

        moveIndex--;

        if (moveIndex < 0) {

            moveIndex =
                    moveOptions.size() - 1;
        }
    }

    private void nextMove() {

        if (moveOptions.isEmpty()) {
            return;
        }

        moveIndex++;

        if (moveIndex >=
                moveOptions.size()) {

            moveIndex = 0;
        }
    }

    private void cancelSelection() {

        selectedPiece = null;

        moveOptions.clear();

        moveIndex = 0;

        mode = Mode.SELECT_PIECE;
    }

    private void commitMove() {

        if (selectedPiece == null ||
                moveOptions.isEmpty()) {
            return;
        }

        ArrayList<Integer> moveSequence =
                moveOptions.get(moveIndex);

        int destination =
                moveSequence.getLast();

        int targetRow =
                destination / 10;

        int targetCol =
                destination % 10;

        int originRow =
                selectedPiece.pos() / 10;

        int originCol =
                selectedPiece.pos() % 10;

        board[targetRow][targetCol] =
                selectedPiece.getPieceChar();

        if (targetRow == 0 &&
                board[targetRow][targetCol]
                        == playerChar) {

            board[targetRow][targetCol] =
                    playerKingChar;
        }

        board[originRow][originCol] =
                emptyChar;

        BoardFunctions.clearJumpedPieces(
                selectedPiece,
                moveSequence,
                board,
                emptyChar
        );

        if (!botHasLegalMove()) {

            drawBoard();

            System.out.println();
            System.out.println(
                    "PLAYER WINS!");

            running = false;
            return;
        }

        cursorRow = targetRow;
        cursorCol = targetCol;

        cancelSelection();

        BotFunctions.aiPlay(
                board,
                4,
                playerChar,
                playerKingChar,
                botChar,
                botKingChar,
                emptyChar
        );

        if (!playerHasLegalMove()) {

            drawBoard();

            System.out.println();
            System.out.println(
                    "BOT WINS!");

            running = false;
            return;
        }

        positionCursorOnFirstSelectablePiece();
    }

    private void drawBoard() {

        System.out.print(
                "\033[H\033[2J");
        System.out.flush();

        System.out.println();

        System.out.println(
                "W/S = Row Navigation");
        System.out.println(
                "A/D = Left/Right");
        System.out.println(
                "SPACE = Select / Confirm");
        System.out.println(
                "A/D = Cycle Moves");
        System.out.println(
                "Z = Cancel");
        System.out.println(
                "X = Exit");

        System.out.println();

        System.out.println(
                "    0 1 2 3 4 5 6 7");

        for (int r = 0;
             r < 8;
             r++) {

            System.out.print(
                    r + "   ");

            for (int c = 0;
                 c < 8;
                 c++) {

                boolean cursor =
                        r == cursorRow &&
                                c == cursorCol;

                boolean destination =
                        false;

                if (mode ==
                        Mode.SELECT_MOVE &&
                        !moveOptions.isEmpty()) {

                    int move =
                            moveOptions
                                    .get(moveIndex)
                                    .getLast();

                    destination =
                            move / 10 == r
                                    && move % 10 == c;
                }

                if (cursor) {

                    System.out.print(
                            CURSOR_COLOR +
                                    "V " +
                                    RESET
                    );

                    continue;
                }

                if (destination) {

                    System.out.print(
                            MOVE_COLOR +
                                    "V " +
                                    RESET
                    );

                    continue;
                }

                char piece =
                        board[r][c];

                String output;

                if (piece ==
                        playerChar) {

                    output =
                            PLAYER_COLOR +
                                    playerChar +
                                    " ";
                }
                else if (piece ==
                        playerKingChar) {

                    output =
                            PLAYER_COLOR +
                                    playerKingChar +
                                    " ";
                }
                else if (piece ==
                        botChar) {

                    output =
                            BOT_COLOR +
                                    botChar +
                                    " ";
                }
                else if (piece ==
                        botKingChar) {

                    output =
                            BOT_COLOR +
                                    botKingChar +
                                    " ";
                }
                else {

                    output =
                            EMPTY_COLOR +
                                    emptyChar +
                                    " ";
                }

                System.out.print(
                        output + RESET
                );
            }

            System.out.println();
        }

        if (mode ==
                Mode.SELECT_MOVE &&
                !moveOptions.isEmpty()) {

            System.out.println();

            System.out.println(
                    "Move "
                            + (moveIndex + 1)
                            + "/"
                            + moveOptions.size()
            );

            System.out.println(
                    moveOptions.get(
                            moveIndex
                    )
            );
        }
    }

    private char[][] createStartingBoard() {

        char[][] b =
                new char[8][8];

        for (int r = 0;
             r < 8;
             r++) {

            for (int c = 0;
                 c < 8;
                 c++) {

                b[r][c] =
                        emptyChar;
            }
        }

        for (int r = 0;
             r < 3;
             r++) {

            for (int c = 0;
                 c < 8;
                 c++) {

                if ((r + c) % 2 == 1) {

                    b[r][c] =
                            botChar;
                }
            }
        }

        for (int r = 5;
             r < 8;
             r++) {

            for (int c = 0;
                 c < 8;
                 c++) {

                if ((r + c) % 2 == 1) {

                    b[r][c] =
                            playerChar;
                }
            }
        }

        return b;
    }
}