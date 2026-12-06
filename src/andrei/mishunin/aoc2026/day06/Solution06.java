package andrei.mishunin.aoc2026.day06;

import andrei.mishunin.tools.InputReader;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Solution06 {
    private static long solve(String file) {
        List<String> input = InputReader.readAllLines(file);

        Map<Integer, Node> nodes = new HashMap<>();
        input.forEach(s -> Solution06.parseNode(nodes, s));

        Map<Point, Node> grid = unfoldGridAndAssignCoordinates(
                Collections.unmodifiableCollection(nodes.values())
        );

        int squareMiddle = ((int) Math.sqrt(nodes.size())) / 2;

        return grid.get(new Point(squareMiddle, squareMiddle)).id;
    }

    private static Point solve2(
            String file,
            Point expectedNode1,
            Point expectedNode2,
            Point expectedNode3,
            int targetNodeId
    ) {
        List<String> input = InputReader.readAllLines(file);

        Map<Integer, Node> nodes = new HashMap<>();
        input.forEach(s -> Solution06.parseNode(nodes, s));

        unfoldGridAndAssignCoordinates(Collections.unmodifiableCollection(nodes.values()));

        return findAlignedPoint(
                nodes,
                expectedNode1,
                expectedNode2,
                expectedNode3,
                targetNodeId
        );
    }

    private static void parseNode(Map<Integer, Node> nodes, String input) {
        String[] parts = input.split("-");
        int nodeId = Integer.parseInt(parts[0]);
        Node node = nodes.computeIfAbsent(nodeId, Node::new);

        String[] connectionIds = parts[1].split(",");
        for (String connectionId : connectionIds) {
            Node connectedNode = nodes.computeIfAbsent(Integer.parseInt(connectionId), Node::new);
            node.connections.add(connectedNode);
            connectedNode.connections.add(node);
        }
    }

    private static Map<Point, Node> unfoldGridAndAssignCoordinates(Collection<Node> nodes) {
        Node startCorner = null;

        for (Node node : nodes) {
            if (node.connections.size() == 2) {
                startCorner = node;
                break;
            }
        }

        if (startCorner == null) {
            throw new RuntimeException("Corner is not found");
        }

        Map<Point, Node> grid = new HashMap<>();
        startCorner.point = new Point(0, 0);
        grid.put(startCorner.point, startCorner);

        Node current = startCorner;
        int squareSize = (int) Math.sqrt(nodes.size());
        for (int x = 1; x < squareSize; x++) {
            Node next = current.connections.stream()
                    .filter(c -> c.connections.size() < 4 && c.point == null)
                    .findAny()
                    .orElseThrow(() -> new RuntimeException("Square edge is broken"));

            next.point = new Point(x, 0);
            grid.put(next.point, next);
            current = next;
        }

        for (int y = 1; y < squareSize; y++) {
            for (int x = 0; x < squareSize; x++) {
                Node next = grid.get(new Point(x, y - 1)).connections.stream()
                        .filter(n -> n.point == null)
                        .findAny()
                        .orElseThrow(() -> new RuntimeException("Square is broken"));
                next.point = new Point(x, y);
                grid.put(next.point, next);
            }
        }

        return grid;
    }

    private static Point findAlignedPoint(
            Map<Integer, Node> unfoldedNodes,
            Point expectedNode1,
            Point expectedNode2,
            Point expectedNode3,
            int targetNodeId
    ) {
        Point pointNode1 = unfoldedNodes.get(1).point;
        Point pointNode2 = unfoldedNodes.get(2).point;
        Point pointNode3 = unfoldedNodes.get(3).point;
        Point pointTarget = unfoldedNodes.get(targetNodeId).point;

        Point normPointN2 = new Point(
                pointNode2.x - pointNode1.x,
                pointNode2.y - pointNode1.y
        );
        Point normPointN3 = new Point(
                pointNode3.x - pointNode1.x,
                pointNode3.y - pointNode1.y
        );
        Point normPointTarget = new Point(
                pointTarget.x - pointNode1.x,
                pointTarget.y - pointNode1.y
        );

        Point normExpectedPointN2 = new Point(
                expectedNode2.x - expectedNode1.x,
                expectedNode2.y - expectedNode1.y
        );
        Point normExpectedPointN3 = new Point(
                expectedNode3.x - expectedNode1.x,
                expectedNode3.y - expectedNode1.y
        );

        int determinantCurrent = normPointN2.x * normPointN3.y - normPointN2.y * normPointN3.x;
        int determinantExpected = normExpectedPointN2.x * normExpectedPointN3.y - normExpectedPointN2.y * normExpectedPointN3.x;

        if ((determinantCurrent ^ determinantExpected) < 0) {
            // need to flip: determinant has different sign
            normPointN2 = new Point(normPointN2.y, normPointN2.x);
            normPointTarget = new Point(normPointTarget.y, normPointTarget.x);
        }

        int rotationCount = 0;
        while (!normPointN2.equals(normExpectedPointN2)) {
            if (rotationCount == 3) {
                throw new RuntimeException("Can't align vectors");
            }
            normPointN2 = new Point(-normPointN2.y, normPointN2.x);
            normPointTarget = new Point(-normPointTarget.y, normPointTarget.x);
            rotationCount++;
        }

        return new Point(normPointTarget.x + expectedNode1.x, normPointTarget.y + expectedNode1.y);
    }

    static void main() {
        System.out.println("== TEST 1 ==");
        System.out.println(solve("aoc2026/day06/test.txt") == 6);
        System.out.println("== SOLUTION 1 ==");
        System.out.println(solve("aoc2026/day06/input.txt"));
        System.out.println("== TEST 2 ==");
        System.out.println(solve2(
                "aoc2026/day06/test.txt",
                new Point(11, 20),
                new Point(10, 22),
                new Point(12, 20),
                7
        ).equals(new Point(12, 22)));
        System.out.println("== SOLUTION 2 ==");
        System.out.println(solve2(
                "aoc2026/day06/input.txt",
                new Point(47, 30),
                new Point(29, 59),
                new Point(56, 35),
                2026
        ).toResult());
    }

    private static class Node {
        int id;
        Point point;
        Set<Node> connections = new HashSet<>();

        public Node(int id) {
            this.id = id;
        }
    }

    private record Point(int x, int y) {
        public String toResult() {
            return x + "," + y;
        }
    }
}
