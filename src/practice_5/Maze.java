package practice_5;

import java.util.List;
import java.util.Random;

final class Maze {
    static final int STEP_REWARD = -1;

    enum Direction {
        UP(-1, 0), RIGHT(0, 1), DOWN(1, 0), LEFT(0, -1);

        final int rowOffset;
        final int columnOffset;

        Direction(int rowOffset, int columnOffset) {
            this.rowOffset = rowOffset;
            this.columnOffset = columnOffset;
        }
    }

    record Transition(int state, int reward, boolean terminal) {}

    private final int width;
    private final int height;
    private final boolean[] walls;

    Maze(int width, int height, boolean[] walls) {
        this.width = width;
        this.height = height;
        this.walls = walls.clone();
    }

    static Maze generate(int width, int height, double wallProbability, long seed) {
        Random random = new Random(seed);
        for (int attempt = 0; attempt < 10_000; attempt++) {
            boolean[] walls = new boolean[width * height];
            for (int state = 1; state < walls.length - 1; state++) {
                walls[state] = random.nextDouble() < wallProbability;
            }
            Maze maze = new Maze(width, height, walls);
            if (!BreadthFirstSearch.solve(maze).path().isEmpty()) {
                return maze;
            }
        }
        throw new IllegalStateException("No solvable maze generated for seed " + seed);
    }

    int start() {
        return 0;
    }

    int goal() {
        return size() - 1;
    }

    int size() {
        return walls.length;
    }

    boolean isWall(int state) {
        return walls[state];
    }

    int next(int state, Direction direction) {
        int row = state / width + direction.rowOffset;
        int column = state % width + direction.columnOffset;
        if (row < 0 || row >= height || column < 0 || column >= width) {
            return state;
        }
        int next = row * width + column;
        return isWall(next) ? state : next;
    }

    Transition step(int state, Direction direction) {
        if (state == goal()) {
            return new Transition(state, 0, true);
        }
        int next = next(state, direction);
        return new Transition(next, STEP_REWARD, next == goal());
    }

    String render(List<Integer> path) {
        char[] cells = new char[size()];
        for (int state = 0; state < size(); state++) {
            cells[state] = isWall(state) ? '#' : '.';
        }
        for (int state : path) {
            cells[state] = '*';
        }
        cells[start()] = 'S';
        cells[goal()] = 'G';
        StringBuilder grid = new StringBuilder();
        for (int row = 0; row < height; row++) {
            grid.append(cells, row * width, width).append('\n');
        }
        return grid.toString();
    }
}
