package practice_5;

import java.util.List;

final class ValueIteration {
    private static final double TOLERANCE = 1e-10;

    record Result(List<Integer> path, int sweeps, long actionEvaluations) {}

    static Result solve(Maze maze, double gamma) {
        Maze.Direction[] directions = Maze.Direction.values();
        double[] values = new double[maze.size()];
        double[] updated = new double[maze.size()];
        int sweeps = 0;
        long actionEvaluations = 0;
        double maxChange;

        do {
            maxChange = 0;
            for (int state = 0; state < maze.size(); state++) {
                if (maze.isWall(state) || state == maze.goal()) {
                    continue;
                }
                double best = Double.NEGATIVE_INFINITY;
                // Все оценки этого прохода используют значения предыдущего прохода.
                for (Maze.Direction direction : directions) {
                    best = Math.max(best, actionValue(maze, state, direction, values, gamma));
                }
                actionEvaluations += directions.length;
                updated[state] = best;
                maxChange = Math.max(maxChange, Math.abs(best - values[state]));
            }
            double[] previous = values;
            values = updated;
            updated = previous;
            sweeps++;
        } while (maxChange > TOLERANCE);

        double[] finalValues = values;
        List<Integer> path = GreedyRollout.path(maze, state -> {
            int bestAction = 0;
            double best = actionValue(maze, state, directions[0], finalValues, gamma);
            for (int action = 1; action < directions.length; action++) {
                double value = actionValue(maze, state, directions[action], finalValues, gamma);
                if (value > best) {
                    best = value;
                    bestAction = action;
                }
            }
            return bestAction;
        });
        return new Result(path, sweeps, actionEvaluations);
    }

    private static double actionValue(Maze maze, int state, Maze.Direction direction,
                                      double[] values, double gamma) {
        return Maze.STEP_REWARD + gamma * values[maze.next(state, direction)];
    }
}
