package andrei.mishunin.aoc2026.day11;

import andrei.mishunin.tools.InputReader;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongPredicate;

public class Solution11 {
    private static long solve(String file) {
        List<String> input = InputReader.readAllLines(file);
        List<Operation> operations = input.stream()
                .map(Solution11::readOperation)
                .toList();

        long acc = 2026L;
        for (Operation operation : operations) {
            acc = operation.apply(acc);
        }

        return acc;
    }

    private static Operation readOperation(String s) {
        String[] parts = s.split(" ");
        int accSign;
        long value;
        if (parts[2].equals("acc")) {
            accSign = 1;
            value = Long.parseLong(parts[4]);
        } else {
            accSign = -1;
            value = Long.parseLong(parts[2]);
        }
        if (parts.length == 5) {
            return new Operation(accSign, value);
        }

        long compareTo = Long.parseLong(parts[8]);
        LongPredicate filter = ">".equals(parts[7])
                ? acc -> acc > compareTo
                : acc -> acc < compareTo;
        return new Operation(accSign, value, filter);
    }

    private static long solve2(String file) {
        List<String> input = InputReader.readAllLines(file);
        List<RangeOperation> operations = input.stream()
                .map(Solution11::readRangeOperation)
                .toList();

        // "Location IDs are integers"
        // that means [Long.MIN_VALUE, Long.MAX_VALUE]
        // not [Integer.MIN_VALUE, Integer.MAX_VALUE]
        // (I don't like it 😡)
        Map<Range, Long> rangesCounter = Map.of(new Range(
                BigInteger.valueOf(Long.MIN_VALUE),
                BigInteger.valueOf(Long.MAX_VALUE)
        ), 1L);
        for (RangeOperation operation : operations) {
            Map<Range, Long> newRangesCounter = new HashMap<>();
            for (Map.Entry<Range, Long> rangeCounter : rangesCounter.entrySet()) {
                Range range = rangeCounter.getKey();
                long count = rangeCounter.getValue();
                for (Range newRange : operation.apply(range)) {
                    newRangesCounter.compute(newRange, (r, c) -> c == null ? count : (c + count));
                }
            }
            rangesCounter = newRangesCounter;
        }

        BigInteger v2026 = BigInteger.valueOf(2026L);
        return rangesCounter.entrySet().stream()
                .filter(r -> r.getKey().isInRange(v2026))
                .mapToLong(Map.Entry::getValue)
                .sum();
    }

    private static RangeOperation readRangeOperation(String s) {
        String[] parts = s.split(" ");
        int accSign;
        long value;
        if (parts[2].equals("acc")) {
            accSign = 1;
            value = Long.parseLong(parts[4]);
        } else {
            accSign = -1;
            value = Long.parseLong(parts[2]);
        }
        if (parts.length == 5) {
            return new RangeOperation(accSign, value);
        }

        return new RangeOperation(accSign, value, parts[7].charAt(0), Long.parseLong(parts[8]));
    }

    static void main() {
        System.out.println("== TEST 1 ==");
        System.out.println(solve("aoc2026/day11/test.txt") == 3545);
        System.out.println("== SOLUTION 1 ==");
        System.out.println(solve("aoc2026/day11/input.txt"));
        System.out.println("== TEST 2 ==");
        System.out.println(solve2("aoc2026/day11/test.txt") == 40);
        System.out.println("== SOLUTION 2 ==");
        System.out.println(solve2("aoc2026/day11/input.txt"));
    }

    private static class Operation {
        int accSign;
        long value;
        LongPredicate filter = null;

        public Operation(int accSign, long value) {
            this.accSign = accSign;
            this.value = value;
        }

        public Operation(int accSign, long value, LongPredicate filter) {
            this.accSign = accSign;
            this.value = value;
            this.filter = filter;
        }

        public long apply(long acc) {
            if (filter == null || filter.test(acc)) {
                return acc * accSign + value;
            } else {
                return acc;
            }
        }
    }

    private static class RangeOperation {
        int accSign;
        BigInteger value;
        char ifOperator;
        BigInteger ifValue;

        public RangeOperation(int accSign, long value) {
            this.accSign = accSign;
            this.value = BigInteger.valueOf(value);
        }

        public RangeOperation(int accSign, long value, char ifOperator, long ifValue) {
            this.accSign = accSign;
            this.value = BigInteger.valueOf(value);
            this.ifOperator = ifOperator;
            this.ifValue = BigInteger.valueOf(ifValue);
        }

        public List<Range> apply(Range accRange) {
            if (ifOperator == '<') {
                Range[] newRanges = accRange.splitLeft(ifValue);
                if (newRanges[0] == null) {
                    return List.of(newRanges[1]);
                }
                newRanges[0] = new Range(
                        apply(newRanges[0].l),
                        apply(newRanges[0].r)
                );
                if (newRanges[1] == null) {
                    return List.of(newRanges[0]);
                }
                return List.of(newRanges);
            } else if (ifOperator == '>') {
                Range[] newRanges = accRange.splitRight(ifValue);
                if (newRanges[1] == null) {
                    return List.of(newRanges[0]);
                }
                newRanges[1] = new Range(
                        apply(newRanges[1].l),
                        apply(newRanges[1].r)
                );
                if (newRanges[0] == null) {
                    return List.of(newRanges[1]);
                }
                return List.of(newRanges);
            } else {
                return List.of(new Range(
                        apply(accRange.l),
                        apply(accRange.r)
                ));
            }
        }

        private BigInteger apply(BigInteger acc) {
            if (accSign < 0) {
                return value.subtract(acc);
            } else {
                return value.add(acc);
            }
        }
    }

    private record Range(BigInteger l, BigInteger r) {
        private Range(BigInteger l, BigInteger r) {
            if (l.compareTo(r) <= 0) {
                this.l = l;
                this.r = r;
            } else {
                this.l = r;
                this.r = l;
            }
        }

        /**
         * @return if acc < v: [l,v) [v,r]
         */
        public Range[] splitLeft(BigInteger v) {
            Range[] ranges = new Range[2];
            if (v.compareTo(l) <= 0) {
                ranges[1] = this;
                return ranges;
            }
            if (v.compareTo(r) > 0) {
                ranges[0] = this;
                return ranges;
            }
            ranges[0] = new Range(l, v.subtract(BigInteger.ONE));
            ranges[1] = new Range(v, r);
            return ranges;
        }

        /**
         * @return if acc > v: [l,v] (v,r]
         */
        public Range[] splitRight(BigInteger v) {
            Range[] ranges = new Range[2];
            if (v.compareTo(l) < 0) {
                ranges[1] = this;
                return ranges;
            }
            if (v.compareTo(r) >= 0) {
                ranges[0] = this;
                return ranges;
            }

            ranges[0] = new Range(l, v);
            ranges[1] = new Range(v.add(BigInteger.ONE), r);
            return ranges;
        }

        public boolean isInRange(BigInteger v) {
            return l.compareTo(v) <= 0 && v.compareTo(r) <= 0;
        }
    }
}
