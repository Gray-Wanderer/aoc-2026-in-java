package andrei.mishunin.aoc2026.day03;

import andrei.mishunin.tools.InputReader;

import java.util.List;

public class Solution03 {
    public static long solve(String file, boolean rotate) {
        List<String> input = InputReader.readAllLines(file);

        char[][] forest = new char[input.size()][];
        for (int i = 0; i < input.size(); i++) {
            forest[i] = input.get(i).toCharArray();
        }

        int n = forest.length;
        int m = forest[0].length;

        long treeSquares = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if (forest[i][j] != '#') {
                    continue;
                }

                int squareLimit = Math.min(n - i, m - j);
                for (int k = 1; k < squareLimit; k++) {
                    int rotationSquareLimit2 = rotate ? Math.min(j + 1, n - i - k) : 1;
                    for (int r = 0; r < rotationSquareLimit2; r++) {
                        if (forest[i + r][j + k] == '#'
                                && forest[i + k][j - r] == '#'
                                && forest[i + k + r][j + k - r] == '#') {
                            treeSquares++;
                        }
                    }
                }
            }
        }

        return treeSquares;
    }

    static void main() {
        System.out.println("== TEST 1 ==");
        System.out.println(solve("aoc2026/day03/test.txt", false) == 91);
        System.out.println("== SOLUTION 1 ==");
        System.out.println(solve("aoc2026/day03/input.txt", false));
        System.out.println("== TEST 2 ==");
        System.out.println(solve("aoc2026/day03/test.txt", true) == 196);
        System.out.println("== SOLUTION 2 ==");
        System.out.println(solve("aoc2026/day03/input.txt", true));
    }
}
