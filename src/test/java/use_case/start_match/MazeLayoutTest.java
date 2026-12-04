package use_case.start_match;

import entity.Maze;
import entity.Wall;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MazeLayoutTest {
    /** 3 x 2 cells; an L-shaped inner wall from the top border down and right. */
    private static final List<String> SMALL = List.of(
            "+--+--+--+",
            "| 1|     |",
            "+  +--+  +",
            "|       2|",
            "+--+--+--+");

    private static final int T = MazeLayout.WALL_THICKNESS;

    @Test
    void readsWallsAndSpawns() {
        MazeLayout layout = MazeLayout.parse(SMALL);

        assertEquals(2, layout.getRows());
        assertEquals(3, layout.getColumns());
        assertTrue(layout.hasWallLeftOf(0, 1));
        assertFalse(layout.hasWallLeftOf(0, 2));
        assertTrue(layout.hasWallAbove(1, 1));
        assertFalse(layout.hasWallAbove(1, 0));
        assertArrayEquals(new int[] {0, 0}, layout.getSpawn1());
        assertArrayEquals(new int[] {1, 2}, layout.getSpawn2());
    }

    @Test
    void writesTheSameTextBack() {
        assertEquals(SMALL, MazeLayout.parse(SMALL).toLines());
    }

    @Test
    void theCellSizeFitsTheScreen() {
        MazeLayout layout = MazeLayout.parse(SMALL);
        int size = layout.cellSize();

        assertTrue(3 * size + T <= MazeLayout.MAX_WIDTH);
        assertTrue(2 * size + T <= MazeLayout.MAX_HEIGHT);
        assertTrue(3 * (size + 1) + T > MazeLayout.MAX_WIDTH || 2 * (size + 1) + T > MazeLayout.MAX_HEIGHT);
    }

    @Test
    void wallsInARowAreMergedIntoOne() {
        Maze maze = MazeLayout.parse(SMALL).toMaze();
        // Top border, bottom border, left border, right border, the inner vertical wall, the inner horizontal wall.
        assertEquals(6, maze.getWalls().size());
        int size = maze.getCellSize();
        Wall top = maze.getWalls().get(0);
        assertEquals(0, top.getX());
        assertEquals(3 * size + T, top.getWidth());
    }

    @Test
    void wallsMeetWithNoGapAndNothingSticksOut() {
        Maze maze = MazeLayout.parse(SMALL).toMaze();
        int size = maze.getCellSize();
        double corner = T / 2.0;
        // The L's corner, where the vertical wall (x = size) meets the horizontal one (y = size): closed.
        assertTrue(maze.blocksCircle(size + corner, size + corner, 0.5));
        assertTrue(maze.blocksCircle(size + corner - T / 2.0 + 0.5, size + corner + T / 2.0 - 0.5, 0.4));
        // Nothing to the left of the corner, below it, or past the free end of the horizontal wall.
        assertFalse(maze.blocksCircle(size - 2, size + corner, 1));
        assertFalse(maze.blocksCircle(size + corner, size + T + 2, 1));
        assertFalse(maze.blocksCircle(2 * size + T + 2, size + corner, 1));
    }

    @Test
    void spawnsAreAtCellCentresAwayFromWalls() {
        MazeLayout layout = MazeLayout.parse(SMALL);
        Maze maze = layout.toMaze();
        double[] centre = layout.centreOf(layout.getSpawn1());
        int size = layout.cellSize();

        assertEquals(T / 2.0 + size / 2.0, centre[0], 1e-9);
        assertEquals(T / 2.0 + size / 2.0, centre[1], 1e-9);
        assertFalse(maze.blocksCircle(centre[0], centre[1], 14));
    }

    @Test
    void rejectsBrokenMaps() {
        assertThrows(IllegalArgumentException.class, () -> MazeLayout.parse(List.of(
                "+--+--+--+",
                "| 1      |",
                "+--+--+--+")));
        assertThrows(IllegalArgumentException.class, () -> MazeLayout.parse(List.of(
                "+--+  +--+",
                "| 1     2|",
                "+--+--+--+")));
        assertThrows(IllegalArgumentException.class, () -> MazeLayout.parse(List.of(
                "+--+--+--+",
                "| 1     2",
                "+--+--+--+")));
        assertThrows(IllegalArgumentException.class, () -> MazeLayout.parse(List.of(
                "+--+--+--+",
                "| 1     2|")));
    }
}
