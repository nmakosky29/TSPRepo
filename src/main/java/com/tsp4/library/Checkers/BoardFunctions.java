package com.tsp4.library.Checkers;

public class BoardFunctions {

    /**
     * Copies the board for bot manipulation
     * @param b
     * @return copied board.
     */
    protected static char[][] copyBoard(char[][] b) {
        char[][] copy = new char[b.length][];
        for (int i = 0; i < b.length; i++) copy[i] = b[i].clone();
        return copy;
    }


}
