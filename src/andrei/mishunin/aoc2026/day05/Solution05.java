package andrei.mishunin.aoc2026.day05;

import andrei.mishunin.tools.InputReader;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Solution05 {
    public static long solve(String file) {
        List<String> input = InputReader.readAllLines(file);

        List<Button> buttons = parseButtons(input.get(0));

        Set<Integer> numbers = new HashSet<>();
        for (Button button1 : buttons) {
            int firstNumber = button1.apply(0);
            for (Button button2 : buttons) {
                int secondNumber = button2.apply(firstNumber);
                for (Button button3 : buttons) {
                    int thirdNumber = button3.apply(secondNumber);
                    numbers.add(thirdNumber);
                }
            }
        }

        return numbers.stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    public static long solve2(String file) {
        List<String> input = InputReader.readAllLines(file);

        List<Button> buttons = parseButtons(input.get(0));

        Set<Integer> numbers = new HashSet<>();
        pressAllButtons(buttons, 0, numbers);

        return numbers.stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    private static List<Button> parseButtons(String input) {
        String[] buttonNames = input.split(" +");
        return Arrays.stream(buttonNames)
                .map(Button::parseButton)
                .toList();
    }

    private static void pressAllButtons(List<Button> buttons, int currentNumber, Set<Integer> numbers) {
        if (currentNumber >= 10000 || numbers.contains(currentNumber)) {
            return;
        }

        numbers.add(currentNumber);

        for (Button button : buttons) {
            pressAllButtons(buttons, button.apply(currentNumber), numbers);
        }
    }

    static void main() {
        System.out.println("== TEST 1 ==");
        System.out.println(solve("aoc2026/day05/test.txt") == 4268);
        System.out.println("== SOLUTION 1 ==");
        System.out.println(solve("aoc2026/day05/input.txt"));
        System.out.println("== TEST 2 ==");
        System.out.println(solve2("aoc2026/day05/test.txt") == 35332647);
        System.out.println("== SOLUTION 2 ==");
        System.out.println(solve2("aoc2026/day05/input.txt"));
    }

    private interface Button {
        int apply(int number);

        static Button parseButton(String name) {
            if ("[oct]".equals(name)) {
                return new OctButton();
            }
            if ("[bksp]".equals(name)) {
                return new BkspButton();
            }
            if (name.length() == 3) {
                return new AppendButton(name.charAt(1) - '0');
            }
            if (name.charAt(1) == '*') {
                return new MultButton(name.charAt(2) - '0');
            }
            if (name.charAt(1) == '/') {
                return new DivideButton(name.charAt(2) - '0');
            }
            if (name.charAt(2) == '-' && name.charAt(3) == '>') {
                return new ReplaceButton(name.charAt(1) - '0', name.charAt(4) - '0');
            }

            throw new RuntimeException("Unknown button: " + name);
        }
    }

    private static class AppendButton implements Button {
        int a;

        public AppendButton(int a) {
            this.a = a;
        }

        @Override
        public int apply(int number) {
            return number * 10 + a;
        }
    }

    private static class MultButton implements Button {
        int a;

        public MultButton(int a) {
            this.a = a;
        }

        @Override
        public int apply(int number) {
            return number * a;
        }
    }

    private static class DivideButton implements Button {
        int a;

        public DivideButton(int a) {
            this.a = a;
        }

        @Override
        public int apply(int number) {
            return number / a;
        }
    }

    private static class ReplaceButton implements Button {
        String from;
        String to;

        public ReplaceButton(int from, int to) {
            this.from = Integer.toString(from);
            this.to = Integer.toString(to);
        }

        @Override
        public int apply(int number) {
            return Integer.parseInt(Integer.toString(number).replaceAll(from, to));
        }
    }

    private static class OctButton implements Button {
        @Override
        public int apply(int number) {
            return Integer.parseInt(Integer.toOctalString(number));
        }
    }

    private static class BkspButton extends DivideButton {
        public BkspButton() {
            super(10);
        }
    }
}
