package andrei.mishunin.aoc2026.day04;

import andrei.mishunin.tools.InputReader;

import java.util.List;

public class Solution04 {
    public static long solve(String file) {
        List<String> input = InputReader.readAllLines(file);

        return input.stream()
                .mapToLong(Solution04::findFewestNumberOfInstructions)
                .sum();
    }

    public static long solve2(String file) {
        List<String> input = InputReader.readAllLines(file);

        String superBarcode = String.join("", input);

        return findFewestNumberOfInstructions(superBarcode);
    }

    private static long findFewestNumberOfInstructions(String barcode) {
        char[] colors = barcode.toCharArray();

        for (int programSize = 1; programSize < colors.length; programSize++) {
            if (hasInstructionLoop(colors, programSize)) {
                return programSize;
            }
        }

        return colors.length;
    }

    private static boolean hasInstructionLoop(char[] barcode, int loopLength) {
        for (int instructionIndex = 0; instructionIndex < loopLength; instructionIndex++) {
            char currentColor = '?';

            for (int i = instructionIndex; i < barcode.length; i += loopLength) {
                if (barcode[i] != '?' && barcode[i] != currentColor) {
                    if (currentColor == '?') {
                        currentColor = barcode[i];
                    } else {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    static void main() {
        System.out.println("== TEST 1 ==");
        System.out.println(solve("aoc2026/day04/test1.txt") == 16);
        System.out.println("== SOLUTION 1 ==");
        System.out.println(solve("aoc2026/day04/input.txt"));
        System.out.println("== TEST 2 ==");
        System.out.println(solve2("aoc2026/day04/test2.txt") == 16);
        System.out.println("== SOLUTION 2 ==");
        System.out.println(solve2("aoc2026/day04/input.txt"));
    }
}
