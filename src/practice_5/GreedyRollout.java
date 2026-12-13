package practice_5;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

final class GreedyRollout {
    static List<Integer> path(Maze maze, IntUnaryOperator actionForState) {
        Maze.Direction[] directions = Maze.Direction.values();
        boolean[] visited = new boolean[maze.size()];
        List<Integer> path = new ArrayList<>();
        int state = maze.start();
        path.add(state);

        while (state != maze.goal()) {
            if (visited[state]) {
                return List.of();
            }
            visited[state] = true;
            Maze.Direction action = directions[actionForState.applyAsInt(state)];
            state = maze.step(state, action).state();
            path.add(state);
        }
        return List.copyOf(path);
    }
}
