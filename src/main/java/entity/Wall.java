package entity;

/**
 * An axis-aligned wall segment inside a maze.
 */
public class Wall {
    private final int x;
    private final int y;
    private final int width;
    private final int height;

    public Wall(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Whether a circle overlaps this wall. Finds the point of the wall closest to the
     * circle's centre and checks if it lies strictly inside the circle.
     *
     * @param centerX the circle's centre x (pixels)
     * @param centerY the circle's centre y (pixels)
     * @param radius  the circle's radius (pixels)
     * @return true if the circle overlaps the wall
     */
    public boolean intersectsCircle(double centerX, double centerY, double radius) {
        final double nearestX = Math.max(x, Math.min(centerX, x + width));
        final double nearestY = Math.max(y, Math.min(centerY, y + height));
        final double dx = centerX - nearestX;
        final double dy = centerY - nearestY;
        return dx * dx + dy * dy < radius * radius;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
