package use_case.start_match;

import entity.Tank;

import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks every playable map must pass: presets and random maps alike. */
final class MapChecks {
    private MapChecks() {
    }

    static void assertPlayable(MazeLayout layout, String name) {
        boolean[][] reached = RandomMaze.reachableFromCorner(layout);
        for (int row = 0; row < layout.getRows(); row++) {
            for (int column = 0; column < layout.getColumns(); column++) {
                assertTrue(reached[row][column], name + ": cell (" + row + ", " + column + ") can't be reached");
            }
        }
        assertSymmetric(layout, name);
        assertNoFloatingWalls(layout, name);

        int size = layout.cellSize();
        assertTrue(layout.getColumns() * size + MazeLayout.WALL_THICKNESS <= MazeLayout.MAX_WIDTH, name + " is too wide");
        assertTrue(layout.getRows() * size + MazeLayout.WALL_THICKNESS <= MazeLayout.MAX_HEIGHT, name + " is too tall");
        assertTrue(size - MazeLayout.WALL_THICKNESS >= 2 * Tank.DEFAULT_RADIUS + 10, name + ": corridors too narrow for a tank");
    }

    /** Turning the map 180 degrees gives the same walls, and spawn 1 lands on spawn 2. */
    static void assertSymmetric(MazeLayout layout, String name) {
        int rows = layout.getRows();
        int columns = layout.getColumns();
        for (int row = 0; row <= rows; row++) {
            for (int column = 0; column < columns; column++) {
                assertEquals(layout.hasWallAbove(row, column), layout.hasWallAbove(rows - row, columns - 1 - column),
                        name + ": not symmetric at the top of (" + row + ", " + column + ")");
            }
        }
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column <= columns; column++) {
                assertEquals(layout.hasWallLeftOf(row, column), layout.hasWallLeftOf(rows - 1 - row, columns - column),
                        name + ": not symmetric left of (" + row + ", " + column + ")");
            }
        }
        int[] spawn1 = layout.getSpawn1();
        assertArrayEquals(new int[] {rows - 1 - spawn1[0], columns - 1 - spawn1[1]}, layout.getSpawn2(), name);
    }

    /** Every wall is joined, through other walls, to the outer border. */
    static void assertNoFloatingWalls(MazeLayout layout, String name) {
        int rows = layout.getRows();
        int columns = layout.getColumns();
        boolean[][] reached = new boolean[rows + 1][columns + 1];
        Deque<int[]> queue = new ArrayDeque<>();
        reached[0][0] = true;
        queue.add(new int[] {0, 0});
        while (!queue.isEmpty()) {
            int[] point = queue.poll();
            int row = point[0];
            int column = point[1];
            visit(reached, queue, column > 0 && layout.hasWallAbove(row, column - 1), row, column - 1);
            visit(reached, queue, column < columns && layout.hasWallAbove(row, column), row, column + 1);
            visit(reached, queue, row > 0 && layout.hasWallLeftOf(row - 1, column), row - 1, column);
            visit(reached, queue, row < rows && layout.hasWallLeftOf(row, column), row + 1, column);
        }
        for (int row = 0; row <= rows; row++) {
            for (int column = 0; column <= columns; column++) {
                boolean touched = (column > 0 && layout.hasWallAbove(row, column - 1))
                        || (column < columns && layout.hasWallAbove(row, column))
                        || (row > 0 && layout.hasWallLeftOf(row - 1, column))
                        || (row < rows && layout.hasWallLeftOf(row, column));
                assertTrue(!touched || reached[row][column],
                        name + ": the wall at corner (" + row + ", " + column + ") is floating");
            }
        }
    }

    private static void visit(boolean[][] reached, Deque<int[]> queue, boolean wall, int row, int column) {
        if (wall && !reached[row][column]) {
            reached[row][column] = true;
            queue.add(new int[] {row, column});
        }
    }
}
