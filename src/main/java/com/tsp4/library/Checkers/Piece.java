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
        playerCanJump(b, r, c);
    }

    /**
     * Recursive function that finds all jumps this piece can make.
     * @param b
     * @param r
     * @param c
     * @return
     */
    private void playerCanJump(char[][] b, int r, int c) {
        if ((r-2) < 0) return;

        // Left check
        if ((c-2) >= 0 &&
                b[r-2][c-2] == emptyChar &&
                b[r-1][c-1] != emptyChar &&
                (b[r-1][c-1] == opponentPiece ||
                b[r-1][c-1] == opponentKingPiece)) {
            possibleMoves.add((r-2) * 10 + (c-2));
            playerCanJump(b, r-2, c-2);
        }

        // Right check
        if ((c+2) <= 7 &&
                b[r-2][c+2] == emptyChar &&
                b[r-1][c+1] != emptyChar &&
                (b[r-1][c+1] == opponentPiece ||
                b[r-1][c+1] == opponentKingPiece)) {
            possibleMoves.add((r-2) * 10 + (c+2));
            playerCanJump(b, r-2, c+2);
        }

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
        botCanJump(b, r, c);
    }

    /**
     * Recursive function that finds all jumps this piece can make.
     * @param b
     * @param r
     * @param c
     * @return
     */
    private void botCanJump(char[][] b, int r, int c) {
        if ((r+2) > 7) return;

        // Left check
        if ((c-2) >= 0 &&
                b[r+2][c-2] == emptyChar &&
                b[r+1][c-1] != emptyChar &&
                (b[r+1][c-1] == opponentPiece ||
                b[r+1][c-1] == opponentKingPiece)) {
            possibleMoves.add((r+2) * 10 + (c-2));
            botCanJump(b, r+2, c-2);
        }

        // Right check
        if ((c+2) <= 7 &&
                b[r+2][c+2] == emptyChar &&
                b[r+1][c+1] != emptyChar &&
                (b[r+1][c+1] == opponentPiece ||
                b[r+1][c+1] == opponentKingPiece)) {
            possibleMoves.add((r+2) * 10 + (c+2));
            botCanJump(b, r+2, c+2);
        }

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
        kingCanJump(b, r, c);
    }

    /**
     * Recursive function that finds all jumps this piece can make.
     * @param b
     * @param r
     * @param c
     * @return
     */
    private void kingCanJump(char[][] b, int r, int c) {

        // Bottom-left check
        if ((c-2) >= 0 &&
                (r+2) <= 7 &&
                b[r+2][c-2] == emptyChar &&
                b[r+1][c-1] != emptyChar &&
                !possibleMoves.contains((r+2) * 10 + (c-2)) &&
                (b[r+1][c-1] == opponentPiece ||
                b[r+1][c-1] == opponentKingPiece)) {
            possibleMoves.add((r+2) * 10 + (c-2));
            kingCanJump(b, r+2, c-2);
        }

        // Upper-left check
        if ((c-2) >= 0 &&
                (r-2) >= 0 &&
                b[r-2][c-2] == emptyChar &&
                b[r-1][c-1] != emptyChar &&
                !possibleMoves.contains((r-2) * 10 + (c-2)) &&
                (b[r-1][c-1] == opponentPiece ||
                b[r-1][c-1] == opponentKingPiece)) {
            possibleMoves.add((r-2) * 10 + (c-2));
            kingCanJump(b, r-2, c-2);
        }

        // Bottom-right check
        if ((c+2) <= 7 &&
                (r+2) <= 7 &&
                b[r+2][c+2] == emptyChar &&
                b[r+1][c+1] != emptyChar &&
                !possibleMoves.contains((r+2) * 10 + (c+2)) &&
                (b[r+1][c+1] == opponentPiece ||
                b[r+1][c+1] == opponentKingPiece)) {
            possibleMoves.add((r+2) * 10 + (c+2));
            kingCanJump(b, r+2, c+2);
        }

        // Upper-right check
        if ((c+2) <= 7 &&
                (r-2) >= 0 &&
                b[r-2][c+2] == emptyChar &&
                b[r-1][c+1] != emptyChar &&
                !possibleMoves.contains((r-2) * 10 + (c+2)) &&
                (b[r-1][c+1] == opponentPiece ||
                b[r-1][c+1] == opponentKingPiece)) {
            possibleMoves.add((r-2) * 10 + (c+2));
            kingCanJump(b, r-2, c+2);
        }

    }

    protected ArrayList<ArrayList<Integer>> findJumpSequences() {
        ArrayList<ArrayList<Integer>> sequences = new ArrayList<>();
        if (possibleMoves.isEmpty()) return sequences;
        if (possibleMoves.size() == 1) {
            ArrayList<Integer> sequence = new ArrayList<>();
            sequence.add(possibleMoves.getFirst());
            sequences.add(sequence);
            return sequences;
        }

        int i = 0;
        while (i < possibleMoves.size()) {
            ArrayList<Integer> sequence = new ArrayList<>();
            sequence.add(possibleMoves.get(i));

            int k = i + 1;
            int j = i;
            while (k < possibleMoves.size()) {

                int r = possibleMoves.get(j) / 10;
                int c = possibleMoves.get(j) % 10;
                int r1 = possibleMoves.get(k) / 10;
                int c1 = possibleMoves.get(k) % 10;

                int pr = cell / 10;
                int pc = cell % 10;

                if (abs(r - pr) % 2 == 0 && abs(r - r1) == 2 && abs(c - c1) == 2) {
                    sequence.add(possibleMoves.get(k));
                    k++;
                    j++;
                    continue;
                }
                break;
            }
            i = k;
            sequences.add(sequence);
        }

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
        if (!king) pieceChar = piece;
    }

    /**
     * Returns either "player" or "bot".
     * @return
     */
    protected String getTeam() {
        return team;
    }

}
