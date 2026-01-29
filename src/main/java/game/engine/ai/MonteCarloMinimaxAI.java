package game.engine.ai;

import game.dice.*;
import game.engine.CLIGameController;
import game.engine.GameBoard;
import game.engine.Move;
import game.engine.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MonteCarloMinimaxAI {
    public enum DiceSetContext {
        AVAILABLE,
        FORGOTTEN,
        BONUS
    }

    private static final double POSITIVE_INFINITY = 1e9;
    private static final double NEGATIVE_INFINITY = -1e9;

    private final int searchDepth;
    private final int chanceSamples;
    private final int rolloutDepth;
    private final int rolloutCount;
    private final Random random;

    public MonteCarloMinimaxAI() {
        this(3, 10, 5, 30, 1337L);
    }

    public MonteCarloMinimaxAI(int searchDepth, int chanceSamples, int rolloutDepth, int rolloutCount, long seed) {
        this.searchDepth = Math.max(1, searchDepth);
        this.chanceSamples = Math.max(1, chanceSamples);
        this.rolloutDepth = Math.max(1, rolloutDepth);
        this.rolloutCount = Math.max(1, rolloutCount);
        this.random = new Random(seed);
    }

    public Move chooseMove(CLIGameController controller, Player player, Player opponent, Dice[] diceSet, DiceSetContext context) {
        if (diceSet == null || diceSet.length == 0) {
            return null;
        }
        GameBoard boardClone = controller.getGameBoard().clone();
        Player playerClone = player.clone();
        Player opponentClone = opponent == null ? player.clone() : opponent.clone();
        CLIGameController simController = new CLIGameController(boardClone);

        Dice[] simDiceSet = mapDiceSet(simController, diceSet, context);

        SimState root = new SimState(simController, playerClone, opponentClone);
        DecisionMove bestDecision = null;
        double bestScore = NEGATIVE_INFINITY;
        List<DecisionMove> decisions = buildDecisionMoves(simController, playerClone, simDiceSet);
        orderMoves(decisions, true);
        for (DecisionMove decision : decisions) {
            SimState state = root.copy();
            applyDecision(state, decision, state.maxPlayer, context);
            double score = chanceSample(state, searchDepth - 1, false);
            if (score > bestScore) {
                bestScore = score;
                bestDecision = decision;
            }
        }

        if (bestDecision == null) {
            return null;
        }
        Dice chosenDice = cloneDice(bestDecision.move.getDice());
        return new Move(chosenDice, player.getScoreSheet().getCreatureByColor(chosenDice.getRealm()));
    }

    private double alphaBetaDecision(SimState state, int depth, double alpha, double beta, boolean maximizing, Dice[] diceSet) {
        if (depth <= 0) {
            return monteCarloEvaluate(state, maximizing);
        }
        Player currentPlayer = maximizing ? state.maxPlayer : state.minPlayer;
        List<DecisionMove> moves = buildDecisionMoves(state.controller, currentPlayer, diceSet);
        if (moves.isEmpty()) {
            return monteCarloEvaluate(state, maximizing);
        }
        orderMoves(moves, maximizing);
        double best = maximizing ? NEGATIVE_INFINITY : POSITIVE_INFINITY;
        for (DecisionMove decision : moves) {
            SimState child = state.copy();
            applyDecision(child, decision, currentPlayer, DiceSetContext.AVAILABLE);
            double score = chanceSample(child, depth - 1, !maximizing);
            if (maximizing) {
                if (score > best) {
                    best = score;
                }
                if (best > alpha) {
                    alpha = best;
                }
            } else {
                if (score < best) {
                    best = score;
                }
                if (best < beta) {
                    beta = best;
                }
            }
            if (alpha >= beta) {
                break;
            }
        }
        return best;
    }

    private double chanceSample(SimState state, int depth, boolean maximizing) {
        double total = 0.0;
        for (int i = 0; i < chanceSamples; i++) {
            SimState sampled = state.copy();
            sampled.controller.rollDice();
            Dice[] diceSet = sampled.controller.getAvailableDice();
            total += alphaBetaDecision(sampled, depth, NEGATIVE_INFINITY, POSITIVE_INFINITY, maximizing, diceSet);
        }
        return total / chanceSamples;
    }

    private double monteCarloEvaluate(SimState state, boolean maximizing) {
        double total = 0.0;
        for (int i = 0; i < rolloutCount; i++) {
            SimState rollout = state.copy();
            total += rolloutPlayout(rollout, maximizing);
        }
        return total / rolloutCount;
    }

    private double rolloutPlayout(SimState state, boolean maximizing) {
        boolean currentMax = maximizing;
        for (int i = 0; i < rolloutDepth; i++) {
            state.controller.rollDice();
            Dice[] diceSet = state.controller.getAvailableDice();
            Player current = currentMax ? state.maxPlayer : state.minPlayer;
            List<DecisionMove> moves = buildDecisionMoves(state.controller, current, diceSet);
            if (moves.isEmpty()) {
                break;
            }
            orderMoves(moves, currentMax);
            DecisionMove decision = pickRolloutMove(moves);
            applyDecision(state, decision, current, DiceSetContext.AVAILABLE);
            currentMax = !currentMax;
        }
        return evaluateDifference(state);
    }

    private void applyDecision(SimState state, DecisionMove decision, Player player, DiceSetContext context) {
        state.controller.makeMoveAI(player, decision.move);
        if (context == DiceSetContext.AVAILABLE) {
            if (state.controller.getGameBoard().getAvailableDice().contains(decision.selectedDie)) {
                state.controller.selectDice(decision.selectedDie, player);
            }
        }
    }

    private List<DecisionMove> buildDecisionMoves(CLIGameController controller, Player player, Dice[] diceSet) {
        List<DecisionMove> decisions = new ArrayList<>();
        for (Dice die : diceSet) {
            if (die instanceof ArcanePrism) {
                Dice[] possibleDice = {
                    new RedDice(die.getValue()),
                    controller.getGameBoard().getGreen(),
                    new BlueDice(die.getValue()),
                    new MagentaDice(die.getValue()),
                    new YellowDice(die.getValue())
                };
                for (Dice option : possibleDice) {
                    Move[] moves = controller.getPossibleMovesForADie(player, option);
                    for (Move move : moves) {
                        decisions.add(new DecisionMove(die, move, controller.evaluateDice(player, move.getDice())));
                    }
                }
            } else {
                Move[] moves = controller.getPossibleMovesForADie(player, die);
                for (Move move : moves) {
                    decisions.add(new DecisionMove(die, move, controller.evaluateDice(player, move.getDice())));
                }
            }
        }
        return decisions;
    }

    private void orderMoves(List<DecisionMove> moves, boolean maximizing) {
        moves.sort((a, b) -> maximizing ? Integer.compare(b.heuristic, a.heuristic) : Integer.compare(a.heuristic, b.heuristic));
    }

    private DecisionMove pickRolloutMove(List<DecisionMove> moves) {
        if (moves.isEmpty()) {
            return null;
        }
        int topCount = Math.min(3, moves.size());
        int roll = random.nextInt(10);
        if (roll < 7) {
            return moves.get(random.nextInt(topCount));
        }
        return moves.get(random.nextInt(moves.size()));
    }

    private double evaluateDifference(SimState state) {
        state.maxPlayer.updateGameScore();
        state.minPlayer.updateGameScore();
        int maxScore = state.maxPlayer.getGameScore().getTotalScore();
        int minScore = state.minPlayer.getGameScore().getTotalScore();
        int arcaneDiff = state.maxPlayer.getArcaneBoostsNum() - state.minPlayer.getArcaneBoostsNum();
        int timeWarpDiff = state.maxPlayer.getTimeWarpsNum() - state.minPlayer.getTimeWarpsNum();
        return (maxScore - minScore) + arcaneDiff * 8.0 + timeWarpDiff * 4.0;
    }

    private Dice[] mapDiceSet(CLIGameController controller, Dice[] diceSet, DiceSetContext context) {
        Dice[] mapped = new Dice[diceSet.length];
        List<Dice> sourceList;
        if (context == DiceSetContext.FORGOTTEN) {
            Dice[] forgotten = controller.getGameBoard().getForgottenRealmDice();
            sourceList = new ArrayList<>();
            for (Dice die : forgotten) {
                sourceList.add(die);
            }
        } else {
            sourceList = controller.getGameBoard().getAvailableDice();
        }
        for (int i = 0; i < diceSet.length; i++) {
            Dice die = diceSet[i];
            Dice matched = null;
            if (context != DiceSetContext.BONUS) {
                for (Dice candidate : sourceList) {
                    if (candidate.getRealm() == die.getRealm() && candidate.getValue() == die.getValue()) {
                        matched = candidate;
                        break;
                    }
                }
            }
            mapped[i] = matched == null ? cloneDice(die) : matched;
        }
        return mapped;
    }

    private Dice cloneDice(Dice die) {
        if (die instanceof RedDice) {
            int dragonNumber = ((RedDice) die).getDragonNumber();
            if (dragonNumber == -1) {
                return new RedDice(die.getValue());
            }
            return new RedDice(die.getValue(), dragonNumber + 1);
        }
        if (die instanceof GreenDice) {
            return new GreenDice(die.getValue());
        }
        if (die instanceof BlueDice) {
            return new BlueDice(die.getValue());
        }
        if (die instanceof MagentaDice) {
            return new MagentaDice(die.getValue());
        }
        if (die instanceof YellowDice) {
            return new YellowDice(die.getValue());
        }
        if (die instanceof ArcanePrism) {
            return new ArcanePrism(die.getValue());
        }
        return new Dice(die.getValue());
    }

    private static class DecisionMove {
        private final Dice selectedDie;
        private final Move move;
        private final int heuristic;

        private DecisionMove(Dice selectedDie, Move move, int heuristic) {
            this.selectedDie = selectedDie;
            this.move = move;
            this.heuristic = heuristic;
        }
    }

    private static class SimState {
        private final CLIGameController controller;
        private final Player maxPlayer;
        private final Player minPlayer;

        private SimState(CLIGameController controller, Player maxPlayer, Player minPlayer) {
            this.controller = controller;
            this.maxPlayer = maxPlayer;
            this.minPlayer = minPlayer;
        }

        private SimState copy() {
            GameBoard boardClone = controller.getGameBoard().clone();
            Player maxClone = maxPlayer.clone();
            Player minClone = minPlayer.clone();
            return new SimState(new CLIGameController(boardClone), maxClone, minClone);
        }
    }
}
