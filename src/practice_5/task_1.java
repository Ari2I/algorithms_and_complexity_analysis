package practice_5;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class task_1 {
    private static final long[] DEFAULT_MAZE_SEEDS = {3, 7, 15, 42, 49};
    private static final long FIRST_LEARNING_SEED = 101;
    private static final int LEARNING_RUNS = 10;
    private static final int DEFAULT_TRAINING_EPISODES = 600;
    private static final double GAMMA = 0.98;

    public static void main(String[] args) {
        boolean show = args.length > 0 && args[0].equals("--show");
        int firstSeed = show ? 1 : 0;
        int episodes = DEFAULT_TRAINING_EPISODES;
        long[] seeds;
        try {
            if (args.length > firstSeed && args[firstSeed].startsWith("--episodes=")) {
                episodes = Integer.parseInt(args[firstSeed].substring("--episodes=".length()));
                firstSeed++;
                if (episodes <= 0 || episodes > Integer.MAX_VALUE / LEARNING_RUNS) {
                    throw new NumberFormatException("Invalid episode budget");
                }
            }
            seeds = args.length == firstSeed ? DEFAULT_MAZE_SEEDS
                    : Arrays.stream(args, firstSeed, args.length).mapToLong(Long::parseLong).toArray();
        } catch (NumberFormatException exception) {
            System.err.println("Usage: java -cp out practice_5.task_1 [--show] [--episodes=N] [maze-seed ...]");
            System.exit(2);
            return;
        }

        System.out.println("| Seed | Method | Path length | Training steps | Training success | Evaluation success | Search/planning work |");
        System.out.println("| ---: | :--- | ---: | ---: | ---: | ---: | :--- |");
        for (long seed : seeds) {
            runExperiment(seed, episodes, show);
        }
    }

    private static void runExperiment(long seed, int episodes, boolean show) {
        Maze maze = Maze.generate(15, 15, 0.25, seed);
        BreadthFirstSearch.Result bfs = BreadthFirstSearch.solve(maze);
        ValueIteration.Result valueIteration = ValueIteration.solve(maze, GAMMA);

        int solved = 0;
        int totalLength = 0;
        long trainingSteps = 0;
        int trainingSuccesses = 0;
        List<Integer> firstLearnedPath = List.of();
        for (int run = 0; run < LEARNING_RUNS; run++) {
            long learningSeed = FIRST_LEARNING_SEED + run;
            QLearning.Result learning = QLearning.solve(maze, GAMMA, episodes, learningSeed);
            trainingSteps += learning.trainingSteps();
            trainingSuccesses += learning.trainingSuccesses();
            if (!learning.path().isEmpty()) {
                solved++;
                totalLength += learning.path().size() - 1;
            }
            if (run == 0) {
                firstLearnedPath = learning.path();
            }
        }

        printDeterministicRow(seed, "BFS", bfs.path(), bfs.dequeuedStates() + " vertices");
        String planningWork = valueIteration.sweeps() + " sweeps, "
                + valueIteration.actionEvaluations() + " action evaluations";
        printDeterministicRow(seed, "Value Iteration", valueIteration.path(), planningWork);

        String meanLength = solved == 0 ? "-" : decimal(totalLength / (double) solved);
        System.out.printf("| %d | Q-learning | %s | %s | %s | %s | - |%n", seed, meanLength,
                decimal(trainingSteps / (double) LEARNING_RUNS),
                fraction(trainingSuccesses, episodes * LEARNING_RUNS),
                fraction(solved, LEARNING_RUNS));

        if (show) {
            System.out.printf("%nSeed %d; * marks the path%n", seed);
            printMaze(maze, "BFS", bfs.path());
            printMaze(maze, "Value Iteration", valueIteration.path());
            printMaze(maze, "Q-learning (seed " + FIRST_LEARNING_SEED + ")", firstLearnedPath);
        }
    }

    private static void printDeterministicRow(long seed, String method, List<Integer> path, String work) {
        String length = path.isEmpty() ? "-" : Integer.toString(path.size() - 1);
        System.out.printf("| %d | %s | %s | 0 | - | %s | %s |%n", seed, method, length,
                fraction(path.isEmpty() ? 0 : 1, 1), work);
    }

    private static void printMaze(Maze maze, String label, List<Integer> path) {
        System.out.println(label + (path.isEmpty() ? " (no path)" : " (" + (path.size() - 1) + " moves)"));
        System.out.println(maze.render(path));
    }

    private static String fraction(int successes, int total) {
        return String.format(Locale.ROOT, "%.1f%% (%d/%d)", 100.0 * successes / total, successes, total);
    }

    private static String decimal(double number) {
        return String.format(Locale.ROOT, "%.1f", number);
    }
}
