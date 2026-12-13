package practice_5;

import java.util.List;
import java.util.Random;

final class QLearning {
    private static final double ALPHA = 0.35;
    private static final double INITIAL_EPSILON = 0.9;
    private static final double FINAL_EPSILON = 0.1;

    record Result(List<Integer> path, long trainingSteps, int trainingSuccesses) {}

    static Result solve(Maze maze, double gamma, int episodes, long learningSeed) {
        Random random = new Random(learningSeed);
        Maze.Direction[] directions = Maze.Direction.values();
        double[][] q = new double[maze.size()][directions.length];
        long trainingSteps = 0;
        int trainingSuccesses = 0;

        for (int episode = 0; episode < episodes; episode++) {
            int state = maze.start();
            double progress = episode / (double) Math.max(1, episodes - 1);
            double epsilon = INITIAL_EPSILON + progress * (FINAL_EPSILON - INITIAL_EPSILON);
            for (int step = 0; step < maze.size() && state != maze.goal(); step++) {
                int action = random.nextDouble() < epsilon
                        ? random.nextInt(directions.length) : bestAction(q[state]);
                Maze.Transition transition = maze.step(state, directions[action]);
                int next = transition.state();
                double target = transition.reward();
                // После выхода будущих наград нет.
                if (!transition.terminal()) {
                    target += gamma * q[next][bestAction(q[next])];
                }
                q[state][action] += ALPHA * (target - q[state][action]);
                trainingSteps++;
                state = next;
                if (transition.terminal()) {
                    trainingSuccesses++;
                }
            }
        }
        List<Integer> path = GreedyRollout.path(maze, state -> bestAction(q[state]));
        return new Result(path, trainingSteps, trainingSuccesses);
    }

    private static int bestAction(double[] actionValues) {
        int best = 0;
        for (int action = 1; action < actionValues.length; action++) {
            if (actionValues[action] > actionValues[best]) {
                best = action;
            }
        }
        return best;
    }
}
