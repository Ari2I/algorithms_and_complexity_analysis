package practice_5;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

final class BreadthFirstSearch {
    record Result(List<Integer> path, int dequeuedStates) {}

    static Result solve(Maze maze) {
        int[] parent = new int[maze.size()];
        Arrays.fill(parent, -1);
        Deque<Integer> queue = new ArrayDeque<>();
        Maze.Direction[] directions = Maze.Direction.values();
        parent[maze.start()] = maze.start();
        queue.addLast(maze.start());
        int dequeuedStates = 0;

        while (!queue.isEmpty()) {
            int current = queue.removeFirst();
            dequeuedStates++;
            if (current == maze.goal()) {
                List<Integer> path = new ArrayList<>();
                for (int state = current; state != maze.start(); state = parent[state]) {
                    path.add(state);
                }
                path.add(maze.start());
                Collections.reverse(path);
                return new Result(List.copyOf(path), dequeuedStates);
            }
            for (Maze.Direction direction : directions) {
                int next = maze.next(current, direction);
                if (parent[next] == -1) {
                    // Записываем родителя при добавлении, чтобы не ставить клетку в очередь повторно.
                    parent[next] = current;
                    queue.addLast(next);
                }
            }
        }
        return new Result(List.of(), dequeuedStates);
    }
}
