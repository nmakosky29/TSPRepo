package com.tsp4.library.Checkers;

import java.util.ArrayList;

import static com.tsp4.library.Checkers.BoardFunctions.copyBoard;

public class Piece {

    private boolean king = false;
    private int cell;
    String team;
    private char teamPiece;
    private char opponentPiece;
    private char teamKingPiece;
    private char opponentKingPiece;
    private char emptyChar;
    private ArrayList<Integer> possibleMoves;

    /**
     * Piece initialization.
     * @param cell spawn cell
     * @param team "player" or "bot"
     * @param teamPiece team's piece char
     * @param opponentPiece opponent's piece char
     * @param teamKingPiece team's king piece char
     * @param opponentKingPiece opponent's king piece char
     * @param emptyChar board's empty char
     */
    protected Piece(int cell,
          String team,
          char teamPiece,
          char opponentPiece,
          char teamKingPiece,
          char opponentKingPiece,
          char emptyChar) {
        this.cell = cell;
        this.team = team;
        this.teamPiece = teamPiece;
        this.opponentPiece = opponentPiece;
        this.teamKingPiece = teamKingPiece;
        this.opponentKingPiece = opponentKingPiece;
        this.emptyChar = emptyChar;

        possibleMoves = new ArrayList<>();
    }

    /**
     * Finds all of the cells that this piece can move to, including jumps. Do NOT call this function for getting the
     * possible moves. See setPos() and moves() below for info.
     * @param b board
     * @return an ArrayList of cells that this piece can move to.
     */
    private ArrayList<Integer> findMoves(char[][] b) {

        possibleMoves.clear();

        char[][] bCopy = copyBoard(b);
        ArrayList<Integer> moves = new ArrayList<>();

        int r = cell / 10;
        int c = cell % 10;

        if (king) return kingCanMove(bCopy, r, c, moves);
        if (team.equals("player")) return playerCanMove(bCopy, r, c, moves);
        if (team.equals("bot")) return botCanMove(bCopy, r, c, moves);

        return null;
    }

    /**
     * Finds moves for player's pieces.
     * @param b
     * @param r
     * @param c
     * @param moves
     * @return
     */
    private ArrayList<Integer> playerCanMove(char[][] b, int r, int c, ArrayList<Integer> moves) {
        if ((r-1) < 0) return moves;

        // Left check
        if ((c-1) >= 0 && b[r-1][c-1] == emptyChar) {
            moves.add((r-1) * 10 + (c-1));
        }

        // Right check
        if ((c+1) <= 7 && b[r-1][c+1] == emptyChar) {
            moves.add((r-1) * 10 + (c+1));
        }

        // Jump check
        moves.addAll(playerCanJump(b, r, c, moves));

        return moves;
    }

    /**
     * Recursive function that finds all jumps this piece can make.
     * @param b
     * @param r
     * @param c
     * @param moves
     * @return
     */
    private ArrayList<Integer> playerCanJump(char[][] b, int r, int c, ArrayList<Integer> moves) {
        if ((r-2) < 0) return moves;

        // Left check
        if ((c-2) >= 0 &&
                b[r-2][c-2] == emptyChar &&
                b[r-1][c-1] == opponentPiece &&
                b[r-1][c-1] == opponentPiece &&
                b[r-1][c-1] != emptyChar) {
            moves.add((r-2) * 10 + (c-2));
            moves.addAll(playerCanJump(b, r-2, c-2, moves));
        }

        // Right check
        if ((c+2) >= 0 &&
                b[r-2][c+2] == emptyChar &&
                b[r-1][c+1] == opponentPiece &&
                b[r-1][c+1] == opponentKingPiece &&
                b[r-1][c+1] != emptyChar) {
            moves.add((r-2) * 10 + (c+2));
            moves.addAll(playerCanJump(b, r-2, c+2, moves));
        }

        return moves;
    }

    /**
     * Finds moves for bot's pieces.
     * @param b
     * @param r
     * @param c
     * @param moves
     * @return
     */
    private ArrayList<Integer> botCanMove(char[][] b, int r, int c, ArrayList<Integer> moves) {
        if ((r+1) > 7) return moves;

        // Left check
        if ((c-1) >= 0 && b[r+1][c-1] == emptyChar) {
            moves.add((r+1) * 10 + (c-1));
        }

        // Left check
        if ((c+1) <= 7 && b[r+1][c+1] == emptyChar) {
            moves.add((r+1) * 10 + (c+1));
        }

        // Jump check
        moves.addAll(botCanJump(b, r, c, moves));

        return moves;
    }

    /**
     * Recursive function that finds all jumps this piece can make.
     * @param b
     * @param r
     * @param c
     * @param moves
     * @return
     */
    private ArrayList<Integer> botCanJump(char[][] b, int r, int c, ArrayList<Integer> moves) {
        if ((r+2) < 0) return moves;

        // Left check
        if ((c-2) >= 0 &&
                b[r+2][c-2] == emptyChar &&
                b[r+1][c-1] == opponentPiece &&
                b[r+1][c-1] == opponentKingPiece &&
                b[r+1][c-1] != emptyChar) {
            moves.add((r+2) * 10 + (c-2));
            moves.addAll(botCanJump(b, r+2, c-2, moves));
        }

        // Right check
        if ((c+2) >= 0 &&
                b[r+2][c+2] == emptyChar &&
                b[r+1][c+1] == opponentPiece &&
                b[r+1][c+1] == opponentKingPiece &&
                b[r+1][c+1] != emptyChar) {
            moves.add((r+2) * 10 + (c+2));
            moves.addAll(botCanJump(b, r+2, c+2, moves));
        }

        return moves;
    }

    /**
     * Finds all moves for king pieces.
     * @param b
     * @param r
     * @param c
     * @param moves
     * @return
     */
    private ArrayList<Integer> kingCanMove(char[][] b, int r, int c, ArrayList<Integer> moves) {

        // Bottom-left check
        if ((c-1) >= 0 && b[r+1][c-1] == emptyChar) {
            moves.add((r+1) * 10 + (c-1));
        }

        // Upper-left check
        if ((c-1) >= 0 && b[r-1][c-1] == emptyChar) {
            moves.add((r-1) * 10 + (c-1));
        }

        // Bottom-right check
        if ((c+1) <= 7 && b[r+1][c+1] == emptyChar) {
            moves.add((r+1) * 10 + (c+1));
        }

        // Upper-right check
        if ((c+1) <= 7 && b[r-1][c+1] == emptyChar) {
            moves.add((r+1) * 10 + (c+1));
        }

        // Jump check
        moves.addAll(kingCanJump(b, r, c, moves));

        return moves;
    }

    /**
     * Recursive function that finds all jumps this piece can make.
     * @param b
     * @param r
     * @param c
     * @param moves
     * @return
     */
    private ArrayList<Integer> kingCanJump(char[][] b, int r, int c, ArrayList<Integer> moves) {

        // Bottom-left check
        if ((c-2) >= 0 &&
                (r+2) <= 7 &&
                b[r+2][c-2] == emptyChar &&
                b[r+1][c-1] == opponentPiece &&
                b[r+1][c-1] == opponentKingPiece &&
                b[r+1][c-1] != emptyChar) {
            moves.add((r+2) * 10 + (c-2));
            moves.addAll(kingCanJump(b, r+2, c-2, moves));
        }

        // Upper-left check
        if ((c-2) >= 0 &&
                (r-2) >= 0 &&
                b[r-2][c-2] == emptyChar &&
                b[r-1][c-1] == opponentPiece &&
                b[r-1][c-1] == opponentKingPiece &&
                b[r-1][c-1] != emptyChar) {
            moves.add((r-2) * 10 + (c-2));
            moves.addAll(kingCanJump(b, r-2, c-2, moves));
        }

        // Bottom-right check
        if ((c+2) >= 0 &&
                (r+2) <= 7 &&
                b[r+2][c+2] == emptyChar &&
                b[r+1][c+1] == opponentPiece &&
                b[r+1][c+1] == opponentKingPiece &&
                b[r+1][c+1] != emptyChar) {
            moves.add((r+2) * 10 + (c+2));
            moves.addAll(kingCanJump(b, r+2, c+2, moves));
        }

        // Upper-right check
        if ((c+2) >= 0 &&
                (r-2) >= 0 &&
                b[r-2][c+2] == emptyChar &&
                b[r-1][c+1] == opponentPiece &&
                b[r-1][c+1] == opponentKingPiece &&
                b[r-1][c+1] != emptyChar) {
            moves.add((r-2) * 10 + (c+2));
            moves.addAll(kingCanJump(b, r-2, c+2, moves));
        }

        return moves;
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
     * Sets this piece's position. Call every time its position is updated.
     * Also, automatically updates possible moves from this new position.
     * @param b
     * @param r
     * @param c
     */
    protected void setPos(char[][] b, int r, int c) {
        cell = r * 10 + c;
        possibleMoves = findMoves(b);
    }

    /**
     * Returns an ArrayList of cells that this piece can move to, including jumps. Call this method
     * for getting any move options for a piece.
     * @return
     */
    protected ArrayList<Integer> moves() {
        return possibleMoves;
    }

}
