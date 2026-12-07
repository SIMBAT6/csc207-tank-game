package view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import entity.Maze;
import entity.Wall;

/** Draws the maze on the MAZE layer (UC2): the floor, then the walls as thin lines. */
public final class MazePainter {
    private static final Color FLOOR = new Color(0x273650);
    private static final Color WALL = new Color(0x9FB3CF);

    /**
     * Draws the floor under the whole maze, then every wall.
     *
     * @param graphics where to draw, in maze coordinates
     * @param maze     the maze to draw
     */
    public void paint(Graphics2D graphics, Maze maze) {
        final List<Wall> walls = maze.getWalls();
        // The border walls reach half a wall past the last cell, so the floor covers the walls' full extent.
        int width = maze.getWidth();
        int height = maze.getHeight();
        for (Wall wall : walls) {
            width = Math.max(width, wall.getX() + wall.getWidth());
            height = Math.max(height, wall.getY() + wall.getHeight());
        }
        graphics.setColor(FLOOR);
        graphics.fillRect(0, 0, width, height);

        graphics.setColor(WALL);
        for (Wall wall : walls) {
            graphics.fillRect(wall.getX(), wall.getY(), wall.getWidth(), wall.getHeight());
        }
    }
}
