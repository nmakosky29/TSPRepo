package com.tsp4.library.Checkers;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Random;

import static java.lang.Math.abs;

public class BotFunctions {

    // Immutable objects that store data (think returning multiple values from a method)
    private record SimResult(char[][] board, int moves) {}
    private record WinCheck(char team, Piece piece, ArrayList<Integer> moveSet) {}
    private record Selection(Piece piece, ArrayList<Integer> moveSet) {}

    private static final Random random = new Random();

    /**
     * Returns a value between 0,1.
     * @param x
     * @return
     */
    private static double sigmoid(double x) {
        return 1 / (1 + Math.exp(-x));
    }

    private static boolean isJump(Piece piece, ArrayList<Integer> seq) {
        return abs(seq.getFirst() / 10 - piece.pos() / 10) == 2;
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

        if (select == null || select.piece() == null) return false;

        int r = select.moveSet().getLast() / 10;
        int c = select.moveSet().getLast() % 10;
        int pr = select.piece().pos() / 10;
        int pc = select.piece().pos() % 10;

        b[r][c] = select.piece().getPieceChar();

        if (select.piece().team.equals("bot") && r == 7) {
            b[r][c] = botKingChar;
        } else if (select.piece().team.equals("player") && r == 0) {
            b[r][c] = playerKingChar;
        }

        b[pr][pc] = emptyChar;
        BoardFunctions.clearJumpedPieces(select.piece(), select.moveSet(), b, emptyChar);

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
        AIPlayNode baseNode = new AIPlayNode(maxDepth, null,null, null, -1, b, botChar,
                botKingChar, playerChar, playerKingChar, emptyChar, "bot", "player", 0);

        // Records the team with the best cell and that cell's cell
        WinCheck win = baseNode.checkForPossibleWin();

        if (baseNode.futureNodes.isEmpty()) return null;

        // Clear path to victory
        if (win.team() == botChar) return new Selection(win.piece(), win.moveSet());

        // No obvious winning moves
        if (!baseNode.possibleTeamMoves.isEmpty()) {

            // Creates a list to store move candidates and shuffles them so the bot chooses a random column, rather
            // than the first column every time. Then it chooses the candidate with the lowest player score (best
            // possible bot move) and selects it.
            ArrayList<AIPlayNode> candidates = new ArrayList<>(baseNode.futureNodes);
            Collections.shuffle(candidates, random);
            AIPlayNode lowest = candidates.stream()
                    .min(Comparator.comparingDouble(n -> n.score))
                    .get();
            return new Selection(lowest.piece, lowest.moveSequence);

        }

        return null;
    }

    /**
     * Makes a copy of the given board and simulates the given team's next move on it.
     * @param b
     * @param piece
     * @param set
     * @param team
     * @param teamKing
     * @param teamS
     * @param emptyChar
     * @return the result of the move.
     */
    private static SimResult simulatePlay(char[][] b, Piece piece, ArrayList<Integer> set,
                                          char team, char teamKing, String teamS, char emptyChar) {
        // Copy of given board
        char [][] newBoard = BoardFunctions.copyBoard(b);

        // The final cell in the sequence
        int r = set.getLast() / 10;
        int c = set.getLast() % 10;

        // If the cell is valid, place the piece
        if (r >= 0 && r <= 7 && c >= 0 && c <= 7) {
            newBoard[r][c] = team;
        } else {
            return null;
        }

        // Determines if the piece needs to be crowned
        if (teamS.equals("bot") && r == 7) {
            newBoard[r][c] = teamKing;
        } else if (teamS.equals("player") && r == 0) {
            newBoard[r][c] = teamKing;
        }

        // Gets the origin cell
        int pr = piece.pos() / 10;
        int pc = piece.pos() % 10;

        // Clears origin cell and jumped pieces
        newBoard[pr][pc] = emptyChar;
        BoardFunctions.clearJumpedPieces(piece, set, newBoard, emptyChar);

        return new SimResult(newBoard, set.size());
    }

    /**
     * Static Node class that represents a move.
     */
    private static class AIPlayNode {
        int maxDepth;
        Piece piece;
        ArrayList<Integer> moveSequence;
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
        ArrayList<Piece> teamPieces;
        ArrayList<ArrayList<Integer>> possibleTeamMoves;
        ArrayList<ArrayList<Integer>> sequences;

        AIPlayNode(int maxDepth,
                   Piece piece,
                   ArrayList<Integer> moveSequence,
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
            this.piece = piece;
            this.moveSequence = moveSequence;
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
            teamPieces = new ArrayList<>();
            sequences = new ArrayList<>();

            // Finds all team teamPieces
            for (int i = 0; i < b.length; i++) {
                for (int j = 0; j < b[i].length; j++) {
                    if (b[i][j] == team) {
                        teamPieces.add(new Piece((i * 10 + j), b, teamString, false, team, enemy, enemyKing, emptyChar));
                    }
                    if (b[i][j] == teamKing) {
                        teamPieces.add(new Piece((i * 10 + j), b, teamString, true, teamKing, enemy, enemyKing, emptyChar));
                    }
                }
            }

            // Finds all possible team moves
            for (Piece man : teamPieces) {
                possibleTeamMoves.add(man.moves());
            }

            // Finds all jump sequences for each piece for the given team
            for (Piece man : teamPieces) {
                sequences.addAll(man.findJumpSequences());
            }

        }

        /**
         * Simulates future moves assuming player plays best move
         * @return WinCheck
         */
        protected WinCheck checkForPossibleWin() {

            // This is final node, score it based on # team men - # enemy men
            if (maxDepth < 0) {
                score = BoardFunctions.material(b, team, teamKing)
                        - BoardFunctions.material(b, enemy, enemyKing);
                return new WinCheck(emptyChar, null, null);
            }

            // Determines if there is a jump to be made anywhere
            boolean mustJump = false;
            for (Piece piece : teamPieces) {
                for (ArrayList<Integer> set : piece.findJumpSequences()) {
                    if (isJump(piece, set)) mustJump = true;
                }
            }

            // Simulates a play on the jumping sequence, skip otherwise
            double best = -Double.MAX_VALUE;
            for (Piece piece : teamPieces) {
                for (ArrayList<Integer> set : piece.findJumpSequences()) {

                    if (mustJump && !isJump(piece, set)) continue;   // Allows a sim if this sequence jumps

                    SimResult sim = simulatePlay(b, piece, set, team, teamKing, teamString, emptyChar);
                    if (sim == null) continue;

                    AIPlayNode child = new AIPlayNode(maxDepth - 1, piece, set, this,
                            set.getLast(), sim.board(),
                            enemy, enemyKing, team, teamKing, emptyChar, enemyString,
                            teamString, 0);
                    futureNodes.add(child);

                    child.checkForPossibleWin();
                    best = Math.max(best, -child.score);
                }
            }

            // Finalizes this node's score
            if (futureNodes.isEmpty()) {
                score = -1000;      // Signifies a loss
            } else {
                score = best;
            }

            return new WinCheck(emptyChar, null, null);
        }
    }
}



