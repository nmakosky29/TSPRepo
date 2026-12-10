package com.tsp4.library.Checkers;

import java.util.ArrayList;

import static java.lang.Math.abs;

public class BoardFunctions {

    /**
     * Copies the board for bot manipulation.
     * @param b
     * @return copied board.
     */
    protected static char[][] copyBoard(char[][] b) {
        char[][] copy = new char[b.length][];
        for (int i = 0; i < b.length; i++) copy[i] = b[i].clone();
        return copy;
    }

    /**
     * Clears the jumped pieces for the given move sequence.
     * @param piece
     * @param set
     * @param b
     * @param emptyChar
     */
    protected static void clearJumpedPieces(Piece piece, ArrayList<Integer> set,
                                               char[][] b, char emptyChar) {
        if (set.isEmpty()) return;
        if (set.size() == 1) {
            int move = set.getFirst();
            int r = move / 10;
            int pr = piece.pos() / 10;

            if (abs(r - pr) == 1) return;
        }

        for (int i = 0; i < set.size(); i++) {

            int move;
            if (i == 0) {
                move = piece.pos();
            } else {
                move = set.get(i - 1);
            }

            int row = move / 10;
            int col = move % 10;
            int row2 = set.get(i) / 10;
            int col2 = set.get(i) % 10;

            int jpr;
            int jpc;
            if (row > row2) {
                jpr = row - ((row - row2) / 2);
            } else {
                jpr = (row + row2) / 2;
            }

            if (col > col2) {
                jpc = col - ((col - col2) / 2);
            } else {
                jpc = (col + col2) / 2;
            }

            b[jpr][jpc] = emptyChar;
        }
    }

    /**
     * Counts the number of pieces left on the board for a team.
     * @param b
     * @param man
     * @param king
     * @return
     */
    protected static int material(char[][] b, char man, char king) {
        int n = 0;
        for (char[] row : b) for (char ch : row) {
            if (ch == man) n += 1;
            else if (ch == king) n += 2;
        }
        return n;
    }


}
