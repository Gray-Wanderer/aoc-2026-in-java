package andrei.mishunin.aoc2026.day10;

import andrei.mishunin.tools.InputReader;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;

public class Solution10 {
    private static final int[][] DIRECTIONS = new int[][]{
            {-1, 0}, {0, 1}, {1, 0}, {0, -1}
    };

    private static long solve(String file) {
        List<String> input = InputReader.readAllLines(file);
        List<Maze> mazes = readMazes(input);

        long multBestDistances = 1L;
        for (Maze maze : mazes) {
            multBestDistances *= findPaths(maze);
        }

        return multBestDistances;
    }

    private static long solve2(String file) {
        List<String> input = InputReader.readAllLines(file);
        List<Maze> mazes = readMazes(input);

        long multBestDistances = 1L;
        for (Maze maze : mazes) {
            findPaths(maze);
            buildDistanceToShelters(maze);
            multBestDistances *= findBroadcastPaths(maze);
        }

        return multBestDistances;
    }

    private static List<Maze> readMazes(List<String> input) {
        List<Maze> mazes = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            List<String> maze = new ArrayList<>();
            String top = input.get(i);
            maze.add(top);
            i++;
            do {
                maze.add(input.get(i++));
            } while (!top.equals(input.get(i)));
            maze.add(input.get(i++));
            mazes.add(new Maze(maze));
        }
        return mazes;
    }

    private static int findPaths(Maze maze) {
        for (int robotI = 0; robotI < maze.robots.size(); robotI++) {
            Point current = maze.robots.get(robotI);
            int step = 0;
            Deque<Point> queue = new ArrayDeque<>();
            queue.add(current);
            maze.robotsTraverse[current.i][current.j] = 0;
            while (!queue.isEmpty()) {
                step++;
                int max = queue.size();
                for (int queueI = 0; queueI < max; queueI++) {
                    Point p = queue.removeFirst();
                    if (maze.maze[p.i][p.j] == 'S') {
                        break;
                    }
                    for (int[] d : DIRECTIONS) {
                        int i = p.i + d[0];
                        int j = p.j + d[1];
                        if (maze.isEmptyCell(i, j) && maze.robotsTraverse[i][j] == -1) {
                            queue.add(new Point(i, j));
                            maze.robotsTraverse[i][j] = step;
                        }
                    }
                }
            }
        }

        int sumDistances = 0;
        for (Point shelter : maze.shelters) {
            int distance = maze.robotsTraverse[shelter.i][shelter.j];
            if (distance > 0) {
                sumDistances += distance;
            }
        }
        return sumDistances;
    }

    private static void buildDistanceToShelters(Maze maze) {
        for (Point shelter : maze.shelters) {
            int i = shelter.i;
            int j = shelter.j;
            int currentDistance = maze.robotsTraverse[i][j];
            int reversedDistance = 0;
            maze.distanceToShelters[i][j] = reversedDistance;
            while (maze.maze[i][j] != '@') {
                for (int[] d : DIRECTIONS) {
                    int i1 = i + d[0];
                    int j1 = j + d[1];
                    if (maze.robotsTraverse[i1][j1] != -1 && maze.robotsTraverse[i1][j1] < currentDistance) {
                        i = i1;
                        j = j1;
                        currentDistance--;
                        reversedDistance++;
                        maze.distanceToShelters[i][j] = reversedDistance;
                        break;
                    }
                }
            }
        }

        // Very lazy way to assign weights for all other paths in the maze
        // (anyway, it's not the biggest time-consuming operation)
        int maxDistance = maze.l * maze.h;
        boolean hasChange = true;
        while (hasChange) {
            hasChange = false;
            for (int i = 1; i < maze.h - 1; i++) {
                for (int j = 1; j < maze.l - 1; j++) {
                    if (maze.maze[i][j] == '#' || maze.distanceToShelters[i][j] < maxDistance) {
                        continue;
                    }
                    int minDistance = Integer.MAX_VALUE;
                    for (int[] d : DIRECTIONS) {
                        int i1 = i + d[0];
                        int j1 = j + d[1];
                        if (maze.distanceToShelters[i1][j1] < minDistance) {
                            minDistance = maze.distanceToShelters[i1][j1];
                        }
                    }
                    if (minDistance < maxDistance) {
                        maze.distanceToShelters[i][j] = minDistance + 1;
                        hasChange = true;
                    }
                }
            }
        }
    }

    private static int findBroadcastPaths(Maze maze) {
        MultiPoint current = new MultiPoint(maze, 0, maze.robots);

        Map<List<Point>, MultiPoint> visitedPoints = new HashMap<>();
        PriorityQueue<MultiPoint> queue = new PriorityQueue<>();
        queue.add(current);
        int bestStep = Integer.MAX_VALUE;
        while (!queue.isEmpty()) {
            current = queue.poll();
            if (bestStep <= current.step + current.maxDistance) {
                continue;
            }
            int step = current.step + 1;

            for (int[] direction : DIRECTIONS) {
                MultiPoint nextMP = current.move(maze, step, direction[0], direction[1]);
                MultiPoint visited = visitedPoints.get(nextMP.points);
                if (visited != null && visited.step > nextMP.step) {
                    visitedPoints.remove(visited.points);
                    queue.remove(visited);
                    visited = null;
                }
                if (visited == null) {
                    if (nextMP.arePointsInShelters(maze.shelters)) {
                        bestStep = step;
                    } else if (bestStep > (step + 1)) {
                        queue.add(nextMP);
                        visitedPoints.put(nextMP.points, nextMP);
                    }
                }
            }
        }
        return bestStep;
    }

    static void main() {
        System.out.println("== TEST 1 ==");
        System.out.println(solve("aoc2026/day10/test.txt") == 48384);
        System.out.println("== SOLUTION 1 ==");
        System.out.println(solve("aoc2026/day10/input.txt"));
        System.out.println("== TEST 2 ==");
        System.out.println(solve2("aoc2026/day10/test.txt") == 11424);
        System.out.println("== SOLUTION 2 ==");
        System.out.println(solve2("aoc2026/day10/input.txt"));
    }

    private static class Maze {
        char[][] maze;
        int[][] robotsTraverse;
        int[][] distanceToShelters;
        List<Point> robots;
        Set<Point> shelters;
        int h;
        int l;

        public Maze(List<String> maze) {
            this.maze = new char[maze.size()][];
            for (int i = 0; i < this.maze.length; i++) {
                this.maze[i] = maze.get(i).toCharArray();
            }
            this.h = this.maze.length;
            this.l = this.maze[0].length;
            this.robotsTraverse = new int[h][l];
            for (int[] ints : robotsTraverse) {
                Arrays.fill(ints, -1);
            }

            this.distanceToShelters = new int[robotsTraverse.length][];
            for (int i = 0; i < distanceToShelters.length; i++) {
                distanceToShelters[i] = new int[robotsTraverse[i].length];
                Arrays.fill(distanceToShelters[i], Integer.MAX_VALUE);
            }

            robots = new ArrayList<>();
            shelters = new HashSet<>();
            for (int i = 0; i < h; i++) {
                for (int j = 0; j < l; j++) {
                    if (this.maze[i][j] == '@') {
                        robots.add(new Point(i, j));
                    } else if (this.maze[i][j] == 'S') {
                        shelters.add(new Point(i, j));
                    }
                }
            }

            if (robots.size() > shelters.size()) {
                throw new RuntimeException("Not enough Shelters!");  // Impossible situation
            }
        }

        public boolean isEmptyCell(int i, int j) {
            return maze[i][j] != '#';
        }
    }

    private static class Point {
        int i;
        int j;

        public Point(int i, int j) {
            this.i = i;
            this.j = j;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Point point)) return false;
            return i == point.i && j == point.j;
        }

        @Override
        public int hashCode() {
            return Objects.hash(i, j);
        }
    }

    private static class MultiPoint implements Comparable<MultiPoint> {
        List<Point> points;
        int weight = 0;
        int maxDistance = 0;
        int step;

        public MultiPoint(Maze maze, int step, List<Point> points) {
            this.step = step;
            this.points = points;
            calcWeight(maze);
        }

        private void calcWeight(Maze maze) {
            for (Point point : points) {
                weight += maze.distanceToShelters[point.i][point.j];
                maxDistance = Math.max(maxDistance, maze.distanceToShelters[point.i][point.j]);
            }
            weight += step;
        }

        public boolean arePointsInShelters(Set<Point> shelters) {
            for (Point point : points) {
                if (!shelters.contains(point)) {
                    return false;
                }
            }
            return true;
        }

        public MultiPoint move(Maze maze, int step, int dI, int dJ) {
            List<Point> movedPoints = new ArrayList<>(points.size());
            for (Point p : points) {
                movedPoints.add(maze.isEmptyCell(p.i + dI, p.j + dJ)
                        ? new Point(p.i + dI, p.j + dJ)
                        : p);
            }
            return new MultiPoint(maze, step, movedPoints);
        }

        @Override
        public int compareTo(MultiPoint o) {
            if (this.weight == o.weight) {
                return Integer.compare(this.step, o.step);
            }
            return Integer.compare(this.weight, o.weight);
        }
    }
}
