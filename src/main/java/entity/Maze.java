package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * A grid-based maze made of walls. The maze must be enclosed by outer walls: only walls
 * stop tanks and bullets, there is no invisible boundary.
 * Spawn points come from the map text ('1' and '2' in {@code MazeLayout}, UC2), or from a {@link SpawnPlan} when
 * the Custom rule Random spawn positions is on; empty cells for power-ups are found by Collect Power-Up (UC4).
 */
public class Maze {
    private final int rows;
    private final int cols;
    private final int cellSize;
    private final List<Wall> walls;

    public Maze(int rows, int cols, int cellSize, List<Wall> walls) {
        this.rows = rows;
        this.cols = cols;
        this.cellSize = cellSize;
        this.walls = new ArrayList<>(walls);
    }

    /**
     * Whether a circle at this position would overlap any wall.
     *
     * @param centreX the circle's centre x (pixels)
     * @param centreY the circle's centre y (pixels)
     * @param radius  the circle's radius (pixels)
     * @return true if any wall overlaps the circle
     */
    public boolean blocksCircle(double centreX, double centreY, double radius) {
        boolean blocked = false;
        for (Wall wall : walls) {
            if (wall.intersectsCircle(centreX, centreY, radius)) {
                blocked = true;
                break;
            }
        }
        return blocked;
    }

    /**
     * Whether a point lies inside the maze area (e.g. a wall-piercing bullet has not left it).
     *
     * @param pointX the point's x (pixels)
     * @param pointY the point's y (pixels)
     * @return true if the point is inside the maze
     */
    public boolean contains(double pointX, double pointY) {
        return pointX >= 0 && pointY >= 0 && pointX <= getWidth() && pointY <= getHeight();
    }

    public int getWidth() {
        return cols * cellSize;
    }

    public int getHeight() {
        return rows * cellSize;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getCellSize() {
        return cellSize;
    }

    public List<Wall> getWalls() {
        return new ArrayList<>(walls);
    }
}
