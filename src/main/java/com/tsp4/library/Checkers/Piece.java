package com.tsp4.library.Checkers;

import java.util.ArrayList;

import static com.tsp4.library.Checkers.BoardFunctions.copyBoard;
import static java.lang.Math.abs;

public class Piece {

    private boolean king;
    private int cell;
    String team;
    private char pieceChar;
    private char opponentPiece;
    private char opponentKingPiece;
    private char emptyChar;
    private ArrayList<Integer> possibleMoves;
    private ArrayList<ArrayList<Integer>> jumpPaths = new ArrayList<>();

    /**
     * Piece initialization. Finds moves at initialization as well.
     * @param cell spawn cell
     * @param team "player" or "bot"
     * @param piece the char for this piece (player or bot)
     * @param opponentPiece opponent's piece char
     * @param opponentKingPiece opponent's king piece char
     * @param emptyChar board's empty char
     */
    protected Piece(int cell,
          char[][] b,
          String team,
          Boolean king,
          char piece,
          char opponentPiece,
          char opponentKingPiece,
          char emptyChar) {
        this.cell = cell;
        this.team = team;
        this.king = king;
        this.pieceChar = piece;
        this.opponentPiece = opponentPiece;
        this.opponentKingPiece = opponentKingPiece;
        this.emptyChar = emptyChar;
        possibleMoves = new ArrayList<>();

        findMoves(b);
    }

    /**
     * Finds all of the cells that this piece can move to, including jumps. Do NOT call this function for getting the
     * possible moves. See setPos() and moves() below for info.
     * @param b board
     * @return an ArrayList of cells that this piece can move to.
     */
     private void findMoves(char[][] b) {

        char[][] bCopy = copyBoard(b);

        int r = cell / 10;
        int c = cell % 10;

        if (king) kingCanMove(bCopy, r, c);
        else if (team.equals("player")) playerCanMove(bCopy, r, c);
        else if (team.equals("bot")) botCanMove(bCopy, r, c);
    }

    /**
     * Finds moves for player's pieces.
     * @param b
     * @param r
     * @param c
     * @return
     */
    private void playerCanMove(char[][] b, int r, int c) {
        if ((r-1) < 0) return;

        // Left check
        if ((c-1) >= 0 && b[r-1][c-1] == emptyChar) {
            possibleMoves.add((r-1) * 10 + (c-1));
        }

        // Right check
        if ((c+1) <= 7 && b[r-1][c+1] == emptyChar) {
            possibleMoves.add((r-1) * 10 + (c+1));
        }

        // Jump check
        playerCanJump(b, r, c, new ArrayList<>());
    }

    /**
     * Recursive function that finds all jumps this piece can make.
     * @param b
     * @param r
     * @param c
     * @return
     */
    private void playerCanJump(char[][] b, int r, int c, ArrayList<Integer> path) {
        boolean jumpedFurther = false;

        if ((r-2) >= 0) {

            // Left check
            if ((c-2) >= 0 &&
                    b[r-2][c-2] == emptyChar &&
                    b[r-1][c-1] != emptyChar &&
                    (b[r-1][c-1] == opponentPiece ||
                    b[r-1][c-1] == opponentKingPiece)) {
                int land = (r-2) * 10 + (c-2);
                possibleMoves.add(land);
                ArrayList<Integer> next = new ArrayList<>(path);
                next.add(land);
                playerCanJump(b, r-2, c-2, next);
                jumpedFurther = true;
            }

            // Right check
            if ((c+2) <= 7 &&
                    b[r-2][c+2] == emptyChar &&
                    b[r-1][c+1] != emptyChar &&
                    (b[r-1][c+1] == opponentPiece ||
                    b[r-1][c+1] == opponentKingPiece)) {
                int land = (r-2) * 10 + (c+2);
                possibleMoves.add(land);
                ArrayList<Integer> next = new ArrayList<>(path);
                next.add(land);
                playerCanJump(b, r-2, c+2, next);
                jumpedFurther = true;
            }
        }

        // No further jump from here, so this path is a complete sequence
        if (!jumpedFurther && !path.isEmpty()) jumpPaths.add(path);
    }

    /**
     * Finds moves for bot's pieces.
     * @param b
     * @param r
     * @param c
     * @return
     */
    private void botCanMove(char[][] b, int r, int c) {
        if ((r+1) > 7) return;

        // Left check
        if ((c-1) >= 0 && b[r+1][c-1] == emptyChar) {
            possibleMoves.add((r+1) * 10 + (c-1));
        }

        // Left check
        if ((c+1) <= 7 && b[r+1][c+1] == emptyChar) {
            possibleMoves.add((r+1) * 10 + (c+1));
        }

        // Jump check
        botCanJump(b, r, c, new ArrayList<>());
    }

    /**
     * Recursive function that finds all jumps this piece can make.
     * @param b
     * @param r
     * @param c
     * @return
     */
    private void botCanJump(char[][] b, int r, int c, ArrayList<Integer> path) {
        boolean jumpedFurther = false;

        if ((r+2) <= 7) {

            // Left check
            if ((c - 2) >= 0 &&
                    b[r + 2][c - 2] == emptyChar &&
                    b[r + 1][c - 1] != emptyChar &&
                    (b[r + 1][c - 1] == opponentPiece ||
                            b[r + 1][c - 1] == opponentKingPiece)) {
                int land = (r + 2) * 10 + (c - 2);
                possibleMoves.add(land);
                ArrayList<Integer> next = new ArrayList<>(path);
                next.add(land);
                botCanJump(b, r + 2, c - 2, next);
                jumpedFurther = true;
            }

            // Right check
            if ((c + 2) <= 7 &&
                    b[r + 2][c + 2] == emptyChar &&
                    b[r + 1][c + 1] != emptyChar &&
                    (b[r + 1][c + 1] == opponentPiece ||
                            b[r + 1][c + 1] == opponentKingPiece)) {
                int land = (r + 2) * 10 + (c + 2);
                possibleMoves.add(land);
                ArrayList<Integer> next = new ArrayList<>(path);
                next.add(land);
                botCanJump(b, r + 2, c + 2, next);
                jumpedFurther = true;
            }
        }

        // No further jump from here, so this path is a complete sequence
        if (!jumpedFurther && !path.isEmpty()) jumpPaths.add(path);
    }

    /**
     * Finds all moves for king pieces.
     * @param b
     * @param r
     * @param c
     * @return
     */
    private void kingCanMove(char[][] b, int r, int c) {

        // Bottom-left check
        if ((c-1) >= 0 && (r+1) <= 7 && b[r+1][c-1] == emptyChar) {
            possibleMoves.add((r+1) * 10 + (c-1));
        }

        // Upper-left check
        if ((c-1) >= 0 && (r-1) >= 0 && b[r-1][c-1] == emptyChar) {
            possibleMoves.add((r-1) * 10 + (c-1));
        }

        // Bottom-right check
        if ((c+1) <= 7 && (r+1) <= 7 && b[r+1][c+1] == emptyChar) {
            possibleMoves.add((r+1) * 10 + (c+1));
        }

        // Upper-right check
        if ((c+1) <= 7 && (r-1) >= 0 && b[r-1][c+1] == emptyChar) {
            possibleMoves.add((r-1) * 10 + (c+1));
        }

        // Jump check
        kingCanJump(b, r, c, new ArrayList<>(), new ArrayList<>());
    }

    /**
     * Recursive function that finds all jumps this piece can make.
     * @param b
     * @param r
     * @param c
     * @return
     */
    private void kingCanJump(char[][] b, int r, int c, ArrayList<Integer> path, ArrayList<Integer> captured) {
        boolean jumpedFurther = false;

        // Bottom-left check
        if ((c-2) >= 0 &&
                (r+2) <= 7 &&
                b[r+2][c-2] == emptyChar &&
                b[r+1][c-1] != emptyChar &&
                !captured.contains((r+1) * 10 + (c-1)) &&
                (b[r+1][c-1] == opponentPiece ||
                b[r+1][c-1] == opponentKingPiece)) {
            int land = (r+2) * 10 + (c-2);
            possibleMoves.add(land);
            ArrayList<Integer> next = new ArrayList<>(path);
            next.add(land);
            ArrayList<Integer> nextCaptured = new ArrayList<>(captured);
            nextCaptured.add((r+1) * 10 + (c-1));
            kingCanJump(b, r+2, c-2, next, nextCaptured);
            jumpedFurther = true;
        }

        // Upper-left check
        if ((c-2) >= 0 &&
                (r-2) >= 0 &&
                b[r-2][c-2] == emptyChar &&
                b[r-1][c-1] != emptyChar &&
                !captured.contains((r-1) * 10 + (c-1)) &&
                (b[r-1][c-1] == opponentPiece ||
                b[r-1][c-1] == opponentKingPiece)) {
            int land = (r-2) * 10 + (c-2);
            possibleMoves.add(land);
            ArrayList<Integer> next = new ArrayList<>(path);
            next.add(land);
            ArrayList<Integer> nextCaptured = new ArrayList<>(captured);
            nextCaptured.add((r-1) * 10 + (c-1));
            kingCanJump(b, r-2, c-2, next, nextCaptured);
            jumpedFurther = true;
        }

        // Bottom-right check
        if ((c+2) <= 7 &&
                (r+2) <= 7 &&
                b[r+2][c+2] == emptyChar &&
                b[r+1][c+1] != emptyChar &&
                !captured.contains((r+1) * 10 + (c+1)) &&
                (b[r+1][c+1] == opponentPiece ||
                b[r+1][c+1] == opponentKingPiece)) {
            int land = (r+2) * 10 + (c+2);
            possibleMoves.add(land);
            ArrayList<Integer> next = new ArrayList<>(path);
            next.add(land);
            ArrayList<Integer> nextCaptured = new ArrayList<>(captured);
            nextCaptured.add((r+1) * 10 + (c+1));
            kingCanJump(b, r+2, c+2, next, nextCaptured);
            jumpedFurther = true;
        }

        // Upper-right check
        if ((c+2) <= 7 &&
                (r-2) >= 0 &&
                b[r-2][c+2] == emptyChar &&
                b[r-1][c+1] != emptyChar &&
                !captured.contains((r-1) * 10 + (c+1)) &&
                (b[r-1][c+1] == opponentPiece ||
                b[r-1][c+1] == opponentKingPiece)) {
            int land = (r-2) * 10 + (c+2);
            possibleMoves.add(land);
            ArrayList<Integer> next = new ArrayList<>(path);
            next.add(land);
            ArrayList<Integer> nextCaptured = new ArrayList<>(captured);
            nextCaptured.add((r-1) * 10 + (c+1));
            kingCanJump(b, r-2, c+2, next, nextCaptured);
            jumpedFurther = true;
        }

        // No further jump from here, so this path is a complete sequence
        if (!jumpedFurther && !path.isEmpty()) jumpPaths.add(path);
    }

    /**
     * Finds the jump sequences for this piece.
     * @return
     */
    protected ArrayList<ArrayList<Integer>> findJumpSequences() {
        ArrayList<ArrayList<Integer>> sequences = new ArrayList<>();
        int pr = cell / 10;

        // Simple moves: one row from the piece, each on its own
        for (int m : possibleMoves) {
            if (abs(m / 10 - pr) == 1) {
                ArrayList<Integer> single = new ArrayList<>();
                single.add(m);
                sequences.add(single);
            }
        }

        // Jumps: every complete path, exactly as found
        for (ArrayList<Integer> p : jumpPaths) sequences.add(new ArrayList<>(p));

        return sequences;
    }

    /**
     * Makes this piece a king.
     */
    protected void setKing() {
        king = true;
    }

    /**
     * Returns this piece's king status.
     * @return
     */
    protected boolean isKing() {
        return king;
    }

    /**
     * Get this piece's cell position.
     * @return
     */
    protected int pos() {
        return cell;
    }

    /**
     * Sets this piece's position. Call every time its position is updated after the initialization.
     * Also, automatically updates possible moves from this new position.
     * @param b
     * @param r
     * @param c
     */
    protected void setPos(char[][] b, int r, int c) {

        cell = r * 10 + c;

        possibleMoves.clear();
        jumpPaths.clear();

        findMoves(b);
    }

    /**
     * Returns an ArrayList of cells that this piece can move to, including jumps. Call this method
     * for getting any move options for a piece.
     * @return
     */
    protected ArrayList<Integer> moves() {
        return possibleMoves;
    }

    /**
     * Returns the piece char for this piece (essentially, the team char).
     * @return
     */
    protected char getPieceChar() {
        return pieceChar;
    }

    /**
     * Sets the piece char after instantiation for turning pieces into kings.
     * @param piece
     */
    protected void setPieceChar(char piece) {
        pieceChar = piece;
    }

    /**
     * Returns either "player" or "bot".
     * @return
     */
    protected String getTeam() {
        return team;
    }

}
