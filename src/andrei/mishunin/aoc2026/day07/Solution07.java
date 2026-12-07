package andrei.mishunin.aoc2026.day07;

import andrei.mishunin.tools.InputReader;
import andrei.mishunin.tools.IntPair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Solution07 {
    final Map<String, IntPair> knownPositions = new HashMap<>();
    final List<ShiftInstruction> shiftInstructions = new ArrayList<>();
    final List<BetweenInstruction> betweenInstructions = new ArrayList<>();

    private String solve(String file, String targetLocation) {
        List<String> input = InputReader.readAllLines(file);

        for (String s : input) {
            parse(s);
        }

        Set<String> allLocations = getAllLocations();

        Map<String, Integer> locationToIndex = buildLocationIndexes(allLocations, targetLocation);

        int totalEquations = knownPositions.size() + shiftInstructions.size() + betweenInstructions.size();
        int totalLocations = allLocations.size();
        double[][] matrix = new double[totalEquations][totalLocations];
        DoublePair[] results = new DoublePair[totalEquations];

        fillEquationMatrix(locationToIndex, matrix, results);

        solveEquation(matrix, results);

        for (int i = 1; i < matrix[0].length; i++) {  // final validation
            if (matrix[0][i] != 0) {
                throw new RuntimeException("Something is wrong: index '" + i + "' is not zero.");
            }
        }
        DoublePair coordinate = div(results[0], matrix[0][0]);

        return Math.round(coordinate.i()) + "," + Math.round(coordinate.j());
    }

    private void parse(String input) {
        if (input.contains(" at ")) {
            String[] s = input.split(" is at ");
            String locationId = s[0];
            String[] coordinates = s[1].split(",");

            knownPositions.put(locationId, new IntPair(
                    Integer.parseInt(coordinates[0]),
                    Integer.parseInt(coordinates[1])
            ));
        } else if (input.contains(" from ")) {
            String[] s = input.split(" is ");
            String locationId = s[0];
            String[] s2 = s[1].split(" from ");
            String[] coordinates = s2[0].split(",");
            String locationFrom = s2[1];
            var instruction = new ShiftInstruction(
                    locationId,
                    Integer.parseInt(coordinates[0]),
                    Integer.parseInt(coordinates[1]),
                    locationFrom
            );
            shiftInstructions.add(instruction);

        } else if (input.contains(" between ")) {
            String[] s = input.split(" is between ");
            String locationId = s[0];
            String[] locations = s[1].split(" and ");
            var instruction = new BetweenInstruction(
                    locations[0],
                    locationId,
                    locations[1]
            );
            betweenInstructions.add(instruction);

        } else {
            throw new RuntimeException("Unknown instruction format: " + input);
        }
    }

    private Set<String> getAllLocations() {
        Set<String> allLocations = new HashSet<>();
        for (ShiftInstruction shiftInstruction : shiftInstructions) {
            allLocations.add(shiftInstruction.fromLocation);
            allLocations.add(shiftInstruction.locationId);
        }
        for (BetweenInstruction betweenInstruction : betweenInstructions) {
            allLocations.add(betweenInstruction.location1);
            allLocations.add(betweenInstruction.location2);
            allLocations.add(betweenInstruction.location3);
        }
        allLocations.addAll(knownPositions.keySet());

        return allLocations;
    }

    /**
     * Set targetLocation as 0 and assign other indexes to the rest of locations
     */
    private Map<String, Integer> buildLocationIndexes(Set<String> allLocations, String targetLocation) {
        Map<String, Integer> locationToIndex = new HashMap<>();
        locationToIndex.put(targetLocation, 0);

        int index = 1;
        for (String point : allLocations) {
            if (targetLocation.equals(point)) {
                continue;
            }
            locationToIndex.put(point, index);
            index++;
        }

        return locationToIndex;
    }

    private void fillEquationMatrix(Map<String, Integer> locationToIndex, double[][] matrix, DoublePair[] results) {
        int index = 0;
        for (Map.Entry<String, IntPair> stringIntPairEntry : knownPositions.entrySet()) {
            int locationIndex = locationToIndex.get(stringIntPairEntry.getKey());
            matrix[index][locationIndex] = 1;
            results[index] = new DoublePair(stringIntPairEntry.getValue());
            index++;
        }
        for (ShiftInstruction shiftInstruction : shiftInstructions) {
            int toIndex = locationToIndex.get(shiftInstruction.locationId);
            int fromIndex = locationToIndex.get(shiftInstruction.fromLocation);
            matrix[index][toIndex] = 1;
            matrix[index][fromIndex] = -1;
            results[index] = new DoublePair(shiftInstruction.shift);
            index++;
        }
        DoublePair zeroIntPair = new DoublePair(0, 0);
        for (BetweenInstruction betweenInstruction : betweenInstructions) {
            int start = locationToIndex.get(betweenInstruction.location1);
            int between = locationToIndex.get(betweenInstruction.location2);
            int end = locationToIndex.get(betweenInstruction.location3);
            matrix[index][start] = -1;
            matrix[index][between] = 2;
            matrix[index][end] = -1;
            results[index] = zeroIntPair;
            index++;
        }
    }

    /**
     * Gaussian elimination, focused to solve equation for the 0 index (the target is there)
     */
    private void solveEquation(double[][] matrix, DoublePair[] results) {
        for (int i = 0; i < matrix.length; i++) {
            if (matrix[i][i] == 0) {
                // swap the row to have matrix[i][i] != 0
                for (int j = i + 1; j < matrix.length; j++) {
                    if (matrix[j][i] != 0) {
                        double[] swap = matrix[i];
                        matrix[i] = matrix[j];
                        matrix[j] = swap;
                        DoublePair swapP = results[i];
                        results[i] = results[j];
                        results[j] = swapP;
                        break;
                    }
                }
            }
            if (matrix[i][i] == 0) {
                // try to remove column and start again
                // we can drop it if first row is zero on i column,
                // because all rows below are zero and we are interested only in the first equation
                if (matrix[0][i] != 0) {
                    throw new RuntimeException("Can't remove column: index '" + i + "' is not zero.");
                }
                for (int i2 = 0; i2 < matrix.length; i2++) {
                    for (int j = i + 1; j < matrix[i].length; j++) {
                        matrix[i2][j - 1] = matrix[i2][j];
                    }
                }
                i--;

                continue;
            }

            // Elimination
            for (int i2 = 0; i2 < matrix.length; i2++) {
                if (matrix[i2][i] == 0 || i == i2) {
                    continue;
                }
                for (int j = i + 1; j < matrix[i].length; j++) {
                    matrix[i2][j] -= matrix[i][j] * matrix[i2][i] / matrix[i][i];
                }
                results[i2] = substr(results[i2], div(mult(results[i], matrix[i2][i]), matrix[i][i]));
                matrix[i2][i] = 0;
            }
        }
    }

    static void main() {
        System.out.println("== TEST 1 ==");
        System.out.println(new Solution07().solve("aoc2026/day07/test.txt", "SHOVEL").equals("10185,13797"));
        System.out.println("== SOLUTION 1 ==");
        System.out.println(new Solution07().solve("aoc2026/day07/input.txt", "SHOVEL")); //16477,15111
        System.out.println("== SOLUTION 2 ==");
        System.out.println(new Solution07().solve("aoc2026/day07/input.txt", "X"));  //15797,15050
    }

    private record ShiftInstruction(String locationId, IntPair shift, String fromLocation) {
        public ShiftInstruction(String locationId, int x, int y, String fromLocation) {
            this(locationId, new IntPair(x, y), fromLocation);
        }
    }

    private record BetweenInstruction(String location1, String location2, String location3) {
    }

    private record DoublePair(double i, double j) {
        public DoublePair(IntPair p) {
            this(p.i(), p.j());
        }
    }

    private static DoublePair mult(DoublePair intPair, double n) {
        return new DoublePair(intPair.i() * n, intPair.j() * n);
    }

    private static DoublePair div(DoublePair intPair, double n) {
        return new DoublePair(intPair.i() / n, intPair.j() / n);
    }

    private static DoublePair substr(DoublePair i1, DoublePair i2) {
        return new DoublePair(i1.i() - i2.i(), i1.j() - i2.j());
    }
}
