package com.tsp4.library.Checkers;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Random;

import static java.lang.Math.abs;

public class BotFunctions {

    // Immutable objects that store data (think returning multiple values from a method)
    private record SimResult(char[][] board, int jumps) {}
    private record WinCheck(char team, Piece piece, int move) {}
    private record Selection(Piece piece, int move) {}

    private static final Random random = new Random();

    /**
     * Returns a value between 0,1.
     * @param x
     * @return
     */
    private static double sigmoid(double x) {
        return 1 / (1 + Math.exp(-x));
    }

    /**
     * Call this for the bot's turn. No need to keep a list of bot pieces (unless you have a specific reason),
     * these functions find them automatically to do their thing.
     * @param b
     * @param maxDepth
     * @param playerChar
     * @param playerKingChar
     * @param botChar
     * @param botKingChar
     * @param emptyChar
     * @return true on success, false on failure.
     */
    protected static boolean aiPlay(char[][] b, int maxDepth, char playerChar, char playerKingChar,
                                    char botChar, char botKingChar, char emptyChar) {
        Selection select = aiSelect(b, maxDepth, emptyChar, playerChar, playerKingChar, botChar, botKingChar);

        if (select.piece() == null) return false;

        int r = select.move() / 10;
        int c = select.move() % 10;
        int pr = select.piece().pos() / 10;
        int pc = select.piece().pos() % 10;

        b[r][c] = select.piece().getPieceChar();
        b[pr][pc] = emptyChar;

        return true;
    }

    /**
     * Selects the bot's next move.
     * @param b
     * @param maxDepth
     * @param emptyChar
     * @param playerChar
     * @param botChar
     * @return the column index of the move.
     */
    private static Selection aiSelect(char[][] b, int maxDepth, char emptyChar, char playerChar,
                                char playerKingChar, char botChar, char botKingChar) {

        // Creates the root node, which represents the next immediate cell
        AIPlayNode baseNode = new AIPlayNode(maxDepth, null,-1, b, botChar,
                botKingChar, playerChar, playerKingChar, emptyChar, "bot", "player", 0);

        // Records the team with the best cell and that cell's cell
        WinCheck win = baseNode.checkForPossibleWin();

        // Clear path to victory
        if (win.team() == botChar) return new Selection(win.piece(), win.move());

        // No obvious winning moves
        if (!baseNode.possibleTeamMoves.isEmpty()) {

            // Selects a random cell from possiblePlays
            int selection = baseNode.possibleTeamMoves.get(random.nextInt(baseNode.possibleTeamMoves.size()));

            // Creates a list to store move candidates and shuffles them so the bot chooses a random column, rather
            // than the first column every time. Then it chooses the candidate with the lowest player score (best
            // possible bot move) and selects it.
            ArrayList<AIPlayNode> candidates = new ArrayList<>(baseNode.futureNodes);
            Collections.shuffle(candidates, random);
            AIPlayNode lowest = candidates.stream()
                    .min(Comparator.comparingDouble(n -> n.score))
                    .orElse(null);

            // if the best possible move exists, that is the bot's selection
            if (lowest != null) selection = lowest.cell;

            Piece piece = null;
            for (Piece piece1 : baseNode.teamPieces) {
                if (piece.moves().contains(selection)) piece = piece1;
            }

            // Otherwise, return the random move
            return new Selection(piece, selection);
        }

        return null;
    }

    private static SimResult simulatePlay(char[][] b, Piece piece, int move, char team) {
        char [][] newBoard = BoardFunctions.copyBoard(b);

        int r = move / 10;
        int c = move % 10;

        newBoard[r][c] = team;
        piece.setPos(newBoard, r, c);

        int jumps = 0;
        int pr = piece.pos() / 10;
        int pc = piece.pos() % 10;

        if (abs(pc - c) == 2) {
            jumps = 1;
        } else if (abs(pc - c) == 4 || pc == c && abs(pr - r) == 2) {
            jumps = 2;
        } else if (abs(pc - c) == 6 || abs(pc - c) == 2 && abs(pr - r) == 6) {
            jumps = 3;
        }

        return new SimResult(newBoard, jumps);
    }

    /**
     * Static Node class that represents a move.
     */
    private static class AIPlayNode {
        int maxDepth;
        AIPlayNode previousNode;
        ArrayList<AIPlayNode> futureNodes = new ArrayList<>();
        int cell;
        char[][] b;
        char team;
        char teamKing;
        char enemy;
        char enemyKing;
        char emptyChar;
        String teamString;
        String enemyString;
        double score;
        ArrayList<Piece> teamPieces = new ArrayList<>();
        ArrayList<Integer> possibleTeamMoves;

        AIPlayNode(int maxDepth,
                   AIPlayNode previousNode,
                   int cell,
                   char[][] b,
                   char team,
                   char teamKing,
                   char enemy,
                   char enemyKing,
                   char emptyChar,
                   String teamString,
                   String enemyString,
                   double score) {
            this.maxDepth = maxDepth;
            this.previousNode = previousNode;
            this.cell = cell;
            this.b = b;
            this.team = team;
            this.teamKing = teamKing;
            this.enemy = enemy;
            this.enemyKing = enemyKing;
            this.emptyChar = emptyChar;
            this.teamString = teamString;
            this.enemyString = enemyString;
            this.score = score;
            possibleTeamMoves = new ArrayList<>();

            // Finds all team teamPieces
            for (int i = 0; i < b.length; i++) {
                for (int j = 0; j < b[i].length; j++) {
                    if (b[i][j] == team) {
                        teamPieces.add(new Piece((i * 10 + j), b, teamString, team, enemy, enemyKing, emptyChar));
                    }
                    if (b[i][j] == teamKing) {
                        teamPieces.add(new Piece((i * 10 + j), b, teamString, teamKing, enemy, enemyKing, emptyChar));
                    }
                }
            }

            // Finds all possible team moves
            for (Piece piece : teamPieces) {
                possibleTeamMoves.addAll(piece.moves());
            }
        }

        /**
         * Simulates future moves assuming player plays best move
         * @return WinCheck
         */
        protected WinCheck checkForPossibleWin() {
            double totalJumpScore = 0;
            double jumpWeight = 0.1;
            double totalEnemyNextNodeScore = 0;
            double enemyScoreWeight = 0.001;
            ArrayList<Integer> losingMoves = new ArrayList<>();
            ArrayList<Integer> possibleEnemyMoves = new ArrayList<>();
            ArrayList<Piece> enemyPieces = new ArrayList<>();

            // Finds all enemy pieces
            for (int i = 0; i < b.length; i++) {
                for (int j = 0; j < b[i].length; j++) {
                    if (b[i][j] == enemy) {
                        enemyPieces.add(new Piece((i * 10 + j), b, enemyString, team, enemy, enemyKing, emptyChar));
                    }
                    if (b[i][j] == enemyKing) {
                        enemyPieces.add(new Piece((i * 10 + j), b, enemyString, teamKing, enemy, enemyKing, emptyChar));
                    }
                }
            }

            for (Piece piece : enemyPieces) {
                possibleEnemyMoves.addAll(piece.moves());
            }

            if (maxDepth >= 0) {

                // Simulates the next plays, up to the maxDepth
                for (int move : possibleTeamMoves) {
                    Piece piece = null;

                    for (Piece piece1 : teamPieces) {
                        if (piece1.moves().contains(move)) piece = piece1;
                    }

                    SimResult sim = simulatePlay(b, piece, move, team);

                    // Wins right now
                    if (enemyPieces.isEmpty()) {
                        return new WinCheck(team, piece, move);
                    }

                    if (possibleEnemyMoves.isEmpty()) {
                        return new WinCheck(team, piece, move);
                    }

                    // Simulates next best move
                    AIPlayNode child = new AIPlayNode(maxDepth - 1, previousNode, cell, sim.board(),
                                                        enemy, enemyKing, team, teamKing, emptyChar, enemyString,
                                                        teamString, sim.jumps());
                    futureNodes.add(child);
                    WinCheck result = child.checkForPossibleWin();
                    totalEnemyNextNodeScore = child.score;

                    if (result.team() == team) return new WinCheck(team, piece, move);
                    if (result.team() == enemy) losingMoves.add(move);
                }
            }

            // Ensures it selects no losing plays
            possibleTeamMoves.removeAll(losingMoves);
            score = sigmoid(totalJumpScore * jumpWeight
                    - totalEnemyNextNodeScore * enemyScoreWeight);

            if (!teamPieces.isEmpty()) return new WinCheck(emptyChar, null, -1);
            return new WinCheck(enemy, null, -2);
        }
    }
}
