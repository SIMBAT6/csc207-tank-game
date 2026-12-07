package use_case.start_match;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import entity.Maze;
import entity.Wall;

/**
 * A map drawn as text: a grid of cells with thin walls on the cell edges. For example
 * <pre>
 * +--+--+--+
 * | 1      |
 * +  +--+  +
 * |  |    2|
 * +--+--+--+
 * </pre>
 * Even lines hold the horizontal walls: {@code "--"} after a {@code '+'} is a wall on the top edge of
 * that cell. Odd lines hold the cells: a {@code '|'} is a wall on the left edge of the next cell, and
 * the two characters after it are the cell, where {@code '1'} and {@code '2'} mark the spawn points.
 * Every line is {@code 3 * columns + 1} characters long and the outer border must be closed.
 *
 * <p>The cell size is chosen so the whole map fits in {@link #MAX_WIDTH} x {@link #MAX_HEIGHT}
 * (the game screen above its bottom strip), so smaller grids get wider corridors.</p>
 */
final class MazeLayout {
    static final int WALL_THICKNESS = 6;
    static final int MAX_WIDTH = 800;
    static final int MAX_HEIGHT = 556;

    /** Characters each cell takes on a line: a {@code '+'} or {@code '|'}, then two for the cell itself. */
    private static final int CHARS_PER_CELL = 3;
    /** The smallest map is one cell: a wall line, a cell line and another wall line. */
    private static final int MIN_LINES = 3;

    private final int rows;
    private final int columns;
    /** Walls on the top edges: horizontal[r][c] is the top of cell (r, c), and r goes up to rows (the bottom). */
    private final boolean[][] horizontal;
    /** Walls on the left edges: vertical[r][c] is the left of cell (r, c), and c goes up to columns (the right). */
    private final boolean[][] vertical;
    private int[] spawn1;
    private int[] spawn2;

    /**
     * A grid with every wall in place and spawns in opposite corners, for the generator to carve.
     *
     * @param rows    the number of cell rows
     * @param columns the number of cell columns
     */
    MazeLayout(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
        horizontal = new boolean[rows + 1][columns];
        vertical = new boolean[rows][columns + 1];
        for (boolean[] line : horizontal) {
            Arrays.fill(line, true);
        }
        for (boolean[] line : vertical) {
            Arrays.fill(line, true);
        }
        spawn1 = new int[] {0, 0};
        spawn2 = new int[] {rows - 1, columns - 1};
    }

    /**
     * Reads a map in the text format above.
     *
     * @param lines the map, one string per line
     * @return the map's walls and spawn points
     * @throws IllegalArgumentException if the text is malformed, the border is open or a spawn is missing
     */
    static MazeLayout parse(List<String> lines) {
        final int width = checkShape(lines);
        final MazeLayout layout = new MazeLayout(lines.size() / 2, (width - 1) / CHARS_PER_CELL);
        layout.spawn1 = null;
        layout.spawn2 = null;
        for (int line = 0; line < lines.size(); line++) {
            final String text = lines.get(line);
            if (text.length() != width) {
                throw new IllegalArgumentException("line " + line + " has the wrong length");
            }
            if (line % 2 == 0) {
                layout.readWallLine(line / 2, text);
            }
            else {
                layout.readCellLine(line / 2, text);
            }
        }
        if (layout.spawn1 == null || layout.spawn2 == null) {
            throw new IllegalArgumentException("a map needs spawn points 1 and 2");
        }
        if (!layout.hasClosedBorder()) {
            throw new IllegalArgumentException("the outer border must be closed");
        }
        return layout;
    }

    /**
     * Checks the number of lines and the length of the first one.
     *
     * @param lines the map, one string per line
     * @return the length every line must have
     * @throws IllegalArgumentException if there are too few lines, an even number of them, or the first line's
     *                                  length does not fit whole cells
     */
    private static int checkShape(List<String> lines) {
        if (lines.size() < MIN_LINES || lines.size() % 2 == 0) {
            throw new IllegalArgumentException("a map needs an odd number of lines, at least 3");
        }
        final int width = lines.get(0).length();
        if (width < CHARS_PER_CELL + 1 || (width - 1) % CHARS_PER_CELL != 0) {
            throw new IllegalArgumentException("each line must be 3 * columns + 1 characters long");
        }
        return width;
    }

    private void readWallLine(int row, String text) {
        for (int column = 0; column < columns; column++) {
            horizontal[row][column] = text.charAt(CHARS_PER_CELL * column + 1) == '-';
        }
    }

    private void readCellLine(int row, String text) {
        for (int column = 0; column <= columns; column++) {
            vertical[row][column] = text.charAt(CHARS_PER_CELL * column) == '|';
            if (column == columns) {
                break;
            }
            final String cell = text.substring(CHARS_PER_CELL * column + 1, CHARS_PER_CELL * (column + 1));
            if (cell.indexOf('1') >= 0) {
                spawn1 = new int[] {row, column};
            }
            else if (cell.indexOf('2') >= 0) {
                spawn2 = new int[] {row, column};
            }
        }
    }

    private boolean hasClosedBorder() {
        boolean closed = true;
        for (int column = 0; column < columns; column++) {
            closed = closed && horizontal[0][column] && horizontal[rows][column];
        }
        for (int row = 0; row < rows; row++) {
            closed = closed && vertical[row][0] && vertical[row][columns];
        }
        return closed;
    }

    /**
     * Writes the map back in the text format.
     *
     * @return the map, one string per line
     */
    List<String> toLines() {
        final List<String> lines = new ArrayList<>();
        for (int row = 0; row <= rows; row++) {
            lines.add(wallLine(row));
            if (row < rows) {
                lines.add(cellLine(row));
            }
        }
        return List.copyOf(lines);
    }

    private String wallLine(int row) {
        final StringBuilder walls = new StringBuilder();
        for (int column = 0; column < columns; column++) {
            walls.append('+');
            if (horizontal[row][column]) {
                walls.append("--");
            }
            else {
                walls.append("  ");
            }
        }
        return walls.append('+').toString();
    }

    private String cellLine(int row) {
        final StringBuilder cells = new StringBuilder();
        for (int column = 0; column <= columns; column++) {
            if (vertical[row][column]) {
                cells.append('|');
            }
            else {
                cells.append(' ');
            }
            if (column < columns) {
                cells.append(cellText(row, column));
            }
        }
        return cells.toString();
    }

    private String cellText(int row, int column) {
        String text = "  ";
        if (row == spawn1[0] && column == spawn1[1]) {
            text = " 1";
        }
        else if (row == spawn2[0] && column == spawn2[1]) {
            text = " 2";
        }
        return text;
    }

    /**
     * The largest cell size that fits the map in MAX_WIDTH x MAX_HEIGHT.
     *
     * @return the side of a cell (pixels)
     */
    int cellSize() {
        return Math.min((MAX_WIDTH - WALL_THICKNESS) / columns, (MAX_HEIGHT - WALL_THICKNESS) / rows);
    }

    /**
     * Builds the maze. Walls in a row are merged into one, and every wall reaches half a wall's thickness
     * past its end points, so walls that meet close the corner with no gap and nothing sticks out.
     *
     * @return the maze with its walls in pixels
     */
    Maze toMaze() {
        final int size = cellSize();
        final List<Wall> walls = new ArrayList<>();
        addHorizontalWalls(walls, size);
        addVerticalWalls(walls, size);
        return new Maze(rows, columns, size, walls);
    }

    private void addHorizontalWalls(List<Wall> walls, int size) {
        for (int row = 0; row <= rows; row++) {
            int column = 0;
            while (column < columns) {
                if (!horizontal[row][column]) {
                    column++;
                    continue;
                }
                final int start = column;
                while (column < columns && horizontal[row][column]) {
                    column++;
                }
                walls.add(new Wall(start * size, row * size, (column - start) * size + WALL_THICKNESS, WALL_THICKNESS));
            }
        }
    }

    private void addVerticalWalls(List<Wall> walls, int size) {
        for (int column = 0; column <= columns; column++) {
            int row = 0;
            while (row < rows) {
                if (!vertical[row][column]) {
                    row++;
                    continue;
                }
                final int start = row;
                while (row < rows && vertical[row][column]) {
                    row++;
                }
                walls.add(new Wall(column * size, start * size, WALL_THICKNESS, (row - start) * size + WALL_THICKNESS));
            }
        }
    }

    /**
     * The centre of a cell in maze coordinates.
     *
     * @param cell the cell, as {row, column}
     * @return the centre, as {x, y} (pixels)
     */
    double[] centreOf(int[] cell) {
        final int size = cellSize();
        return new double[] {
            WALL_THICKNESS / 2.0 + cell[1] * size + size / 2.0,
            WALL_THICKNESS / 2.0 + cell[0] * size + size / 2.0,
        };
    }

    int getRows() {
        return rows;
    }

    int getColumns() {
        return columns;
    }

    int[] getSpawn1() {
        return spawn1.clone();
    }

    int[] getSpawn2() {
        return spawn2.clone();
    }

    boolean hasWallAbove(int row, int column) {
        return horizontal[row][column];
    }

    boolean hasWallLeftOf(int row, int column) {
        return vertical[row][column];
    }

    void setWallAbove(int row, int column, boolean wall) {
        horizontal[row][column] = wall;
    }

    void setWallLeftOf(int row, int column, boolean wall) {
        vertical[row][column] = wall;
    }
}
