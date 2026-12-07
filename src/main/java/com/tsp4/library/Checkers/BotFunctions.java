package com.tsp4.library.Checkers;

public class BotFunctions {

    /**
     * Returns a value between 0,1.
     * @param x
     * @return
     */
    private static double sigmoid(double x) {
        return 1 / (1 + Math.exp(-x));
    }

}
