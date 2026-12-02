package andrei.mishunin.aoc2026.day02;

import andrei.mishunin.tools.InputReader;

import java.util.List;

public class Solution02 {
    private static final int RAINBOW_COLOR_COUNT = 6;
    private static final char START_COLOR = 'r';
    private static final char[] COLOR_REVERSED = new char[]{'r', 'v', 'b', 'g', 'y', 'o'};

    private static int getColorIndex(char color) {
        return switch (color) {
            case 'r' -> 0;
            case 'o' -> 1;
            case 'y' -> 2;
            case 'g' -> 3;
            case 'b' -> 4;
            case 'v' -> 5;
            default -> throw new RuntimeException("Invalid color");
        };
    }

    private static int getDistance(char currentColor, char nextColor) {
        int currentIndex = getColorIndex(currentColor);
        int nextIndex = getColorIndex(nextColor);
        return (RAINBOW_COLOR_COUNT + (nextIndex - currentIndex - 1)) % RAINBOW_COLOR_COUNT + 1;
    }

    public static long solve(String file) {
        List<String> input = InputReader.readAllLines(file);
        char[] program = input.get(0).toCharArray();
        char currentColor = START_COLOR;

        long totalTravel = 0;
        for (char nextColor : program) {
            totalTravel += getDistance(currentColor, nextColor);
            currentColor = nextColor;
        }

        return totalTravel;
    }

    public static long solve2(String file) {
        List<String> input = InputReader.readAllLines(file);
        char[] program = input.get(0).toCharArray();

        int[] colorCounterMap = new int[256];
        for (char c : program) {
            colorCounterMap[c]++;
        }

        char currentColor = START_COLOR;
        long totalTravel = 0;

        for (char nextColor : COLOR_REVERSED) {
            if (colorCounterMap[nextColor] == 0) {
                continue;
            }

            totalTravel += getDistance(currentColor, nextColor) + (colorCounterMap[nextColor] - 1) * 6L;
            currentColor = nextColor;
        }

        return totalTravel;
    }

    static void main() {
        System.out.println("== TEST 1 ==");
        System.out.println(solve("aoc2026/day02/test1.txt") == 30L);
        System.out.println("== SOLUTION 1 ==");
        System.out.println(solve("aoc2026/day02/input.txt"));
        System.out.println("== TEST 2 ==");
        System.out.println(solve2("aoc2026/day02/test2.txt") == 55L);
        System.out.println("== SOLUTION 2 ==");
        System.out.println(solve2("aoc2026/day02/input.txt"));
    }
}
