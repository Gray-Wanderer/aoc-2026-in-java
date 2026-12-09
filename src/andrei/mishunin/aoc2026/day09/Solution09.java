package andrei.mishunin.aoc2026.day09;

import andrei.mishunin.tools.InputReader;
import andrei.mishunin.tools.IntPair;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Solution09 {
    char[][] mainboard;
    int mainboardHigh;
    int mainboardLength;
    Map<IntPair, BrokenArea> knownBrokenAreas = new HashMap<>();
    int mainboardLoopLength = 0;

    public long solve(String file) {
        List<String> input = InputReader.readAllLines(file);

        mainboard = input.stream()
                .map(String::toCharArray)
                .toArray(char[][]::new);
        mainboardHigh = mainboard.length;
        mainboardLength = mainboard[0].length;

        restoreMainboard();

        return getPrintCost();
    }

    public long solve2(String file) {
        List<String> input = InputReader.readAllLines(file);

        mainboard = input.stream()
                .map(String::toCharArray)
                .toArray(char[][]::new);
        mainboardHigh = mainboard.length;
        mainboardLength = mainboard[0].length;

        restoreMainboard();

        fullMainboardRestore();

        printBoard(); // Just because I like it

        return getPrintCost();
    }

    /**
     * The main idea: restore broken areas instead of trying to restore all traces one by one
     * <p>
     * This works for my input (less than 0.5 sec), but I'm not sure that it works for everyone in the same way
     */
    private void fullMainboardRestore() {
        mainboardLoopLength = mainboardHigh * mainboardLength;
        for (char[] chars : mainboard) {
            for (char c : chars) {
                if (c == '#') {
                    mainboardLoopLength--;
                }
            }
        }

        // I use LinkedHashSet to not fall in unpredictable infinite loop of recalculation!
        Set<BrokenArea> brokenAreasToRecalculate = new LinkedHashSet<>();
        while (true) {
            BrokenArea currentBrokenArea;
            int currentPosition = 0;
            if (!brokenAreasToRecalculate.isEmpty()) {
                currentBrokenArea = brokenAreasToRecalculate.iterator().next();
                brokenAreasToRecalculate.remove(currentBrokenArea);
                currentPosition = currentBrokenArea.tracesToTry.length - 1;  // we want to continue from the last successful state  
            } else {
                currentBrokenArea = getNextBrokenArea();
            }

            if (currentBrokenArea == null) {
                return; // we are done
            }

            Set<BrokenArea> newAreasToRecalculate = findSolutionOrDotsToRecalculate(currentBrokenArea, currentPosition);
            brokenAreasToRecalculate.addAll(newAreasToRecalculate);
        }
    }

    private Set<BrokenArea> findSolutionOrDotsToRecalculate(BrokenArea brokenArea, int currentNode) {
        while (currentNode >= 0) {
            IntPair ij = brokenArea.affectedTraces.get(currentNode);
            char nextTrace = getNextToConnect(ij.i(), ij.j(), brokenArea.tracesToTry[currentNode]);
            if (nextTrace == 0) {
                brokenArea.tracesToTry[currentNode] = '.';
                mainboard[ij.i()][ij.j()] = '.';
                currentNode--;
            } else {
                brokenArea.tracesToTry[currentNode] = nextTrace;
                mainboard[ij.i()][ij.j()] = nextTrace;
                currentNode++;
                if (currentNode == brokenArea.tracesToTry.length) {  //time to check loops
                    for (IntPair dot : brokenArea.affectedTraces) {
                        Set<BrokenArea> sets = hasSmallLoop(dot.i(), dot.j());
                        if (!sets.isEmpty()) {
                            currentNode--;
                            brokenArea.affectedAreas.addAll(sets);
                            break;
                        }
                    }
                    if (currentNode == brokenArea.tracesToTry.length) {
                        return Collections.emptySet();
                    }
                }
            }
        }
        brokenArea.affectedAreas.remove(brokenArea);  //remove itself
        return brokenArea.affectedAreas;
    }

    private Set<BrokenArea> hasSmallLoop(int startI, int startJ) {
        int i = startI;
        int j = startJ;
        int iP = i;
        int jP = j;
        int loopLength = 1;
        Set<BrokenArea> affectedBrokenAreas = new LinkedHashSet<>();
        do {
            if (mainboard[i][j] == '.') {
                return Collections.emptySet();  // We don't know yet if there is loop, assume we are good
            } else if (canGoDown(i, j) && i + 1 != iP) {
                iP = i;
                jP = j;
                i++;
            } else if (canGoUp(i, j) && i - 1 != iP) {
                iP = i;
                jP = j;
                i--;
            } else if (canGoRight(i, j) && j + 1 != jP) {
                iP = i;
                jP = j;
                j++;
            } else if (canGoLeft(i, j) && j - 1 != jP) {
                iP = i;
                jP = j;
                j--;
            } else {
                throw new RuntimeException("Impossible state");
            }
            loopLength++;
            BrokenArea affectedBrokenArea = knownBrokenAreas.get(new IntPair(i, j));
            if (affectedBrokenArea != null) {
                affectedBrokenAreas.add(affectedBrokenArea);
            }
        } while (i != startI || j != startJ);
        loopLength--;
        if (loopLength != mainboardLoopLength) {
            return affectedBrokenAreas;
        } else {
            return Collections.emptySet();
        }
    }

    private BrokenArea getNextBrokenArea() {
        IntPair current = null;
        for (int i = 0; i < mainboardHigh; i++) {
            for (int j = 0; j < mainboardLength; j++) {
                if (mainboard[i][j] == '.') {
                    current = new IntPair(i, j);
                    break;
                }
            }
        }

        if (current == null) {
            return null;
        }

        BrokenArea currentBrokenArea = knownBrokenAreas.get(current);
        if (currentBrokenArea != null) { // Reset and return dot area
            Arrays.fill(currentBrokenArea.tracesToTry, '.');
            currentBrokenArea.affectedAreas.clear();
            return currentBrokenArea;
        }

        Set<IntPair> visitedTraces = new HashSet<>();
        List<IntPair> tracesInTheArea = new ArrayList<>();
        Deque<IntPair> tracesToCheck = new LinkedList<>();
        tracesToCheck.add(current);
        while (!tracesToCheck.isEmpty()) {
            current = tracesToCheck.poll();
            if (visitedTraces.contains(current)) {
                continue;
            }
            visitedTraces.add(current);
            tracesInTheArea.add(current);
            int i = current.i();
            int j = current.j();
            if (i > 0 && mainboard[i - 1][j] == '.') {
                tracesToCheck.add(new IntPair(i - 1, j));
            }
            if (j > 0 && mainboard[i][j - 1] == '.') {
                tracesToCheck.add(new IntPair(i, j - 1));
            }
            if (j < mainboardLength - 1 && mainboard[i][j + 1] == '.') {
                tracesToCheck.add(new IntPair(i, j + 1));
            }
            if (i < mainboardHigh - 1 && mainboard[i + 1][j] == '.') {
                tracesToCheck.add(new IntPair(i + 1, j));
            }
            if (j > 0 && mainboard[i][j - 1] == '.') {
                tracesToCheck.add(new IntPair(i, j - 1));
            }
        }

        char[] tracesToTry = new char[tracesInTheArea.size()];
        Arrays.fill(tracesToTry, '.');

        currentBrokenArea = new BrokenArea(tracesInTheArea, tracesToTry);

        for (IntPair dot : tracesInTheArea) {
            knownBrokenAreas.put(dot, currentBrokenArea);
        }

        return currentBrokenArea;
    }

    private void restoreMainboard() {
        boolean hasChanges = true;
        while (hasChanges) {
            hasChanges = false;
            for (int i = 0; i < mainboardHigh; i++) {
                for (int j = 0; j < mainboardLength; j++) {
                    if (tryToConnect(i, j)) {
                        hasChanges = true;
                    }
                }
            }
        }
    }

    private boolean tryToConnect(int i, int j) {
        if (mainboard[i][j] != '.') {
            return false;
        }

        if ((isDownBlocked(i, j) && isRightBlocked(i, j))
                || (isLeftMustConnect(i, j) && isUpMustConnect(i, j))) {
            mainboard[i][j] = 'J';
            return true;
        }
        if ((isDownBlocked(i, j) && isLeftBlocked(i, j))
                || (isRightMustConnect(i, j) && isUpMustConnect(i, j))) {
            mainboard[i][j] = 'L';
            return true;
        }
        if ((isRightBlocked(i, j) && isLeftBlocked(i, j))
                || (isUpMustConnect(i, j) && isDownMustConnect(i, j))) {
            mainboard[i][j] = '|';
            return true;
        }
        if ((isUpBlocked(i, j) && isRightBlocked(i, j))
                || (isLeftMustConnect(i, j) && isDownMustConnect(i, j))) {
            mainboard[i][j] = '7';
            return true;
        }
        if ((isUpBlocked(i, j) && isLeftBlocked(i, j))
                || (isRightMustConnect(i, j) && isDownMustConnect(i, j))) {
            mainboard[i][j] = 'F';
            return true;
        }
        if ((isUpBlocked(i, j) && isDownBlocked(i, j))
                || (isRightMustConnect(i, j) && isLeftMustConnect(i, j))) {
            mainboard[i][j] = '-';
            return true;
        }
        return false;
    }

    private boolean isUpBlocked(int i, int j) {
        if (i <= 0) {
            return true;
        }
        return switch (mainboard[i - 1][j]) {
            case '#', '-', 'L', 'J' -> true;
            default -> false;
        };
    }

    private boolean isDownBlocked(int i, int j) {
        if (i >= mainboardHigh - 1) {
            return true;
        }
        return switch (mainboard[i + 1][j]) {
            case '#', '-', '7', 'F' -> true;
            default -> false;
        };
    }

    private boolean isLeftBlocked(int i, int j) {
        if (j <= 0) {
            return true;
        }
        return switch (mainboard[i][j - 1]) {
            case '#', '|', '7', 'J' -> true;
            default -> false;
        };
    }

    private boolean isRightBlocked(int i, int j) {
        if (j >= mainboardLength - 1) {
            return true;
        }
        return switch (mainboard[i][j + 1]) {
            case '#', '|', 'F', 'L' -> true;
            default -> false;
        };
    }

    private boolean isUpMustConnect(int i, int j) {
        if (i <= 0) {
            return false;
        }
        return switch (mainboard[i - 1][j]) {
            case '|', 'F', '7' -> true;
            default -> false;
        };
    }

    private boolean isDownMustConnect(int i, int j) {
        if (i >= mainboardHigh - 1) {
            return false;
        }
        return switch (mainboard[i + 1][j]) {
            case '|', 'L', 'J' -> true;
            default -> false;
        };
    }

    private boolean isLeftMustConnect(int i, int j) {
        if (j <= 0) {
            return false;
        }
        return switch (mainboard[i][j - 1]) {
            case '-', 'F', 'L' -> true;
            default -> false;
        };
    }

    private boolean isRightMustConnect(int i, int j) {
        if (j >= mainboardLength - 1) {
            return false;
        }
        return switch (mainboard[i][j + 1]) {
            case '-', '7', 'J' -> true;
            default -> false;
        };
    }

    private boolean isUpConnectable(int i, int j) {
        if (i <= 0) {
            return false;
        }
        return switch (mainboard[i - 1][j]) {
            case '.', '|', 'F', '7' -> true;
            default -> false;
        };
    }

    private boolean isDownConnectable(int i, int j) {
        if (i >= mainboardHigh - 1) {
            return false;
        }
        return switch (mainboard[i + 1][j]) {
            case '.', '|', 'L', 'J' -> true;
            default -> false;
        };
    }

    private boolean isLeftConnectable(int i, int j) {
        if (j <= 0) {
            return false;
        }
        return switch (mainboard[i][j - 1]) {
            case '.', '-', 'F', 'L' -> true;
            default -> false;
        };
    }

    private boolean isRightConnectable(int i, int j) {
        if (j >= mainboardLength - 1) {
            return false;
        }
        return switch (mainboard[i][j + 1]) {
            case '.', '-', '7', 'J' -> true;
            default -> false;
        };
    }

    private int getCharacterCost(char c) {
        return switch (c) {
            case '|' -> 2;
            case '-' -> 3;
            case 'F' -> 5;
            case '7' -> 7;
            case 'L' -> 11;
            case 'J' -> 13;
            default -> 0;
        };
    }

    private long getPrintCost() {
        long printCost = 0;

        for (int i = 0; i < mainboardHigh; i++) {
            for (int j = 0; j < mainboardLength; j++) {
                printCost += getCharacterCost(mainboard[i][j]) * (1 + j * 1000L + i);
            }
        }

        return printCost;
    }

    private char getNextToConnect(int i, int j, char current) {
        // Natural order: '-', '.', '7', 'F', 'J', 'L', '|'

        if (current == '.' && isRightConnectable(i, j) && isLeftConnectable(i, j) && !isUpMustConnect(i, j) && !isDownMustConnect(i, j)) {
            return '-';
        }
        if (current < '7' && isLeftConnectable(i, j) && isDownConnectable(i, j) && !isUpMustConnect(i, j) && !isRightMustConnect(i, j)) {
            return '7';
        }
        if (current < 'F' && isRightConnectable(i, j) && isDownConnectable(i, j) && !isUpMustConnect(i, j) && !isLeftMustConnect(i, j)) {
            return 'F';
        }
        if (current < 'J' && isLeftConnectable(i, j) && isUpConnectable(i, j) && !isDownMustConnect(i, j) && !isRightMustConnect(i, j)) {
            return 'J';
        }
        if (current < 'L' && isRightConnectable(i, j) && isUpConnectable(i, j) && !isLeftMustConnect(i, j) && !isDownMustConnect(i, j)) {
            return 'L';
        }
        if (current < '|' && isUpConnectable(i, j) && isDownConnectable(i, j) && !isRightMustConnect(i, j) && !isLeftMustConnect(i, j)) {
            return '|';
        }
        return 0;
    }

    private boolean canGoUp(int i, int j) {
        if (i == 0) {
            return false;
        }
        return switch (mainboard[i][j]) {
            case '|', 'L', 'J' -> true;
            default -> false;
        };
    }

    private boolean canGoDown(int i, int j) {
        if (i == mainboardHigh - 1) {
            return false;
        }
        return switch (mainboard[i][j]) {
            case '|', '7', 'F' -> true;
            default -> false;
        };
    }

    private boolean canGoLeft(int i, int j) {
        if (j == 0) {
            return false;
        }
        return switch (mainboard[i][j]) {
            case '-', '7', 'J' -> true;
            default -> false;
        };
    }

    private boolean canGoRight(int i, int j) {
        if (j == mainboardLength - 1) {
            return false;
        }
        return switch (mainboard[i][j]) {
            case '-', 'F', 'L' -> true;
            default -> false;
        };
    }

    private void printBoard() {
        for (int i = 0; i < mainboardHigh; i++) {
            for (int j = 0; j < mainboardLength; j++) {
                char toPrint = switch (mainboard[i][j]) {
                    case '|' -> '│';
                    case '-' -> '─';
                    case 'F' -> '┌';
                    case '7' -> '┐';
                    case 'L' -> '└';
                    case 'J' -> '┘';
                    case '.' -> '╳';
                    case '#' -> '▓';
                    default -> throw new RuntimeException();
                };
                System.out.print(toPrint);
            }
            System.out.println();
        }
    }

    static void main() {
        System.out.println("== TEST 1 ==");
        System.out.println(new Solution09().solve("aoc2026/day09/test.txt") == 1853455);
        System.out.println("== SOLUTION 1 ==");
        System.out.println(new Solution09().solve("aoc2026/day09/input.txt"));
        System.out.println("== TEST 2 ==");
        System.out.println(new Solution09().solve2("aoc2026/day09/test.txt") == 2663193);
        System.out.println("== SOLUTION 2 ==");
        System.out.println(new Solution09().solve2("aoc2026/day09/input.txt"));
    }

    private static class BrokenArea {
        List<IntPair> affectedTraces;
        char[] tracesToTry;
        Set<BrokenArea> affectedAreas;

        public BrokenArea(List<IntPair> affectedTraces, char[] tracesToTry) {
            this.affectedTraces = affectedTraces;
            this.tracesToTry = tracesToTry;
            this.affectedAreas = new LinkedHashSet<>();
        }
    }
}
