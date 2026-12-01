package andrei.mishunin.aoc2026.day01;

import andrei.mishunin.tools.InputReader;
import andrei.mishunin.tools.LongPair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

public class Solution01 {
    public static LongPair solve(String file) {
        List<String> input = InputReader.readAllLines(file);
        Map<Integer, int[]> idCounters = new HashMap<>();

        for (String s : input) {
            int[] idCounter = idCounters.computeIfAbsent(Integer.valueOf(s), k -> new int[]{k, 0});
            idCounter[1]++;
        }

        List<int[]> counters = new ArrayList<>(idCounters.values());
        counters.sort((a, b) -> b[1] - a[1]);

        Iterator<int[]> top = counters.iterator();
        long topIdMult = (long) top.next()[0] * top.next()[0] * top.next()[0];

        ListIterator<int[]> tail = counters.listIterator(counters.size());
        long tailIdMult = (long) tail.previous()[0] * tail.previous()[0] * tail.previous()[0];

        return new LongPair(topIdMult, tailIdMult);
    }

    static void main() {
        System.out.println("== TEST 1 ==");
        System.out.println(solve("aoc2026/day01/test.txt").i());
        System.out.println("== SOLUTION 1 ==");
        System.out.println(solve("aoc2026/day01/input.txt").i());
        System.out.println("== TEST 2 ==");
        System.out.println(solve("aoc2026/day01/test.txt").j());
        System.out.println("== SOLUTION 2 ==");
        System.out.println(solve("aoc2026/day01/input.txt").j());
    }
}
