package andrei.mishunin.aoc2026.day08;

import andrei.mishunin.tools.InputReader;

import java.util.List;

public class Solution08 {
    public static String solve(String file, long passwordLengthShift) {
        List<String> input = InputReader.readAllLines(file);

        String seed = input.get(0).substring("Seed: ".length());
        long passwordStart = Integer.parseInt(input.get(1).substring("Password start: ".length())) + passwordLengthShift;
        int passwordLength = Integer.parseInt(input.get(2).substring("Password length: ".length()));
        long passwordEnd = passwordStart + passwordLength;

        StringBuilder result = new StringBuilder();
        for (long i = passwordStart - 1; i < passwordEnd - 1; i++) {
            result.append(seed.charAt(findSourcePositionForChar(seed.length(), i)));
        }

        return result.toString();
    }

    private static int findSourcePositionForChar(int seedLen, long charPosition) {
        while (charPosition >= seedLen) {
            long step = 0L;
            long startInterval;
            long endInterval = seedLen - 1;
            do {
                step++;
                startInterval = endInterval + 1;
                endInterval = endInterval + step;
            } while (charPosition > endInterval);

            long charPositionInTargetInterval = charPosition - startInterval;
            long startStepInterval = step - 1;
            long charPositionInSourceInterval = step - charPositionInTargetInterval - 1;
            charPosition = startStepInterval + charPositionInSourceInterval;
        }
        return (int) charPosition;
    }

    static void main() {
        System.out.println("== TEST 1 ==");
        System.out.println(solve("aoc2026/day08/test.txt", 0L).equals("dceacbed"));
        System.out.println("== SOLUTION 1 ==");
        System.out.println(solve("aoc2026/day08/input.txt", 0L));
        System.out.println("== TEST 2 ==");
        System.out.println(solve("aoc2026/day08/test.txt", 100000000000000L).equals("edebcaac"));
        System.out.println("== SOLUTION 2 ==");
        System.out.println(solve("aoc2026/day08/input.txt", 100000000000000L));
    }
}
