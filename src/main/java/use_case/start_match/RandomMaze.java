package use_case.start_match;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Generates a random map in the {@link MazeLayout} text format:
 * <ol>
 *   <li>carve a maze depth-first, which gives long winding corridors and long walls;</li>
 *   <li>carve every wall together with its copy turned 180 degrees about the centre, so both players
 *       get the same map from opposite corners;</li>
 *   <li>open up some wall ends so there are several routes (loops), without leaving any wall floating.</li>
 * </ol>
 */
final class RandomMaze {
    /**
     * The grid sizes a random map can have, as {rows, columns}. Never both even: then the centre of the map is
     * on a cell or on a single wall, which joins the two mirrored halves without making a loop around a wall.
     */
    static final int[][] SIZES = {{7, 10}, {8, 11}, {9, 13}};
    /** Share of the inner walls opened afterwards to make loops. */
    static final double LOOPS = 0.12;

    private static final int[][] DIRECTIONS = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

    private RandomMaze() {
    }

    static List<String> generate() {
        return generate(new Random());
    }

    static List<String> generate(Random random) {
        final int[] size = SIZES[random.nextInt(SIZES.length)];
        return generate(size[0], size[1], LOOPS, random).toLines();
    }

    /** A wall between two cells, or on the border: the top edge of a cell, or its left edge. */
    private static final class Edge {
        private final boolean top;
        private final int row;
        private final int column;

        Edge(boolean top, int row, int column) {
            this.top = top;
            this.row = row;
            this.column = column;
        }

        /** The edge between two side-by-side cells. */
        static Edge between(int row, int column, int otherRow, int otherColumn) {
            if (row == otherRow) {
                return new Edge(false, row, Math.max(column, otherColumn));
            }
            return new Edge(true, Math.max(row, otherRow), column);
        }

        /** The same edge after turning the map 180 degrees. */
        Edge mirror(MazeLayout layout) {
            if (top) {
                return new Edge(true, layout.getRows() - row, layout.getColumns() - 1 - column);
            }
            return new Edge(false, layout.getRows() - 1 - row, layout.getColumns() - column);
        }

        boolean isWall(MazeLayout layout) {
            return top ? layout.hasWallAbove(row, column) : layout.hasWallLeftOf(row, column);
        }

        /** Removes this wall and its mirror image. */
        void open(MazeLayout layout) {
            for (Edge edge : new Edge[] {this, mirror(layout)}) {
                if (edge.top) {
                    layout.setWallAbove(edge.row, edge.column, false);
                }
                else {
                    layout.setWallLeftOf(edge.row, edge.column, false);
                }
            }
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Edge)) {
                return false;
            }
            final Edge edge = (Edge) other;
            return top == edge.top && row == edge.row && column == edge.column;
        }

        @Override
        public int hashCode() {
            return Objects.hash(top, row, column);
        }

        /** The two lattice points the edge runs between, as {row, column} pairs. */
        int[][] ends() {
            if (top) {
                return new int[][] {{row, column}, {row, column + 1}};
            }
            return new int[][] {{row, column}, {row + 1, column}};
        }
    }

    static MazeLayout generate(int rows, int columns, double loops, Random random) {
        final MazeLayout layout = new MazeLayout(rows, columns);
        carve(layout, random);
        connectEverything(layout, random);
        openWallEnds(layout, loops, random);
        return layout;
    }

    /** Depth-first carving from the top-left corner; each step is copied to the mirrored cell. */
    private static void carve(MazeLayout layout, Random random) {
        final int rows = layout.getRows();
        final int columns = layout.getColumns();
        final boolean[][] visited = new boolean[rows][columns];
        final Deque<int[]> stack = new ArrayDeque<>();
        visit(visited, 0, 0, rows, columns);
        stack.push(new int[] {0, 0});
        while (!stack.isEmpty()) {
            final int[] cell = stack.peek();
            final List<int[]> next = new ArrayList<>();
            for (int[] direction : DIRECTIONS) {
                final int row = cell[0] + direction[0];
                final int column = cell[1] + direction[1];
                if (row >= 0 && column >= 0 && row < rows && column < columns && !visited[row][column]) {
                    next.add(new int[] {row, column});
                }
            }
            if (next.isEmpty()) {
                stack.pop();
                continue;
            }
            final int[] chosen = next.get(random.nextInt(next.size()));
            Edge.between(cell[0], cell[1], chosen[0], chosen[1]).open(layout);
            visit(visited, chosen[0], chosen[1], rows, columns);
            stack.push(chosen);
        }
    }

    private static void visit(boolean[][] visited, int row, int column, int rows, int columns) {
        visited[row][column] = true;
        visited[rows - 1 - row][columns - 1 - column] = true;
    }

    /**
     * Carving one half also carves the other, so the two halves may not meet. Opens walls between the reachable
     * part and the rest until every cell can be reached, preferring the wall at the centre of the map: it is its
     * own mirror image, so opening it joins the halves without making a loop that would leave a wall floating.
     */
    private static void connectEverything(MazeLayout layout, Random random) {
        while (true) {
            final boolean[][] reachable = reachableFromCorner(layout);
            final List<Edge> bridges = new ArrayList<>();
            for (int row = 0; row < layout.getRows(); row++) {
                for (int column = 0; column < layout.getColumns(); column++) {
                    if (column + 1 < layout.getColumns() && reachable[row][column] != reachable[row][column + 1]) {
                        bridges.add(new Edge(false, row, column + 1));
                    }
                    if (row + 1 < layout.getRows() && reachable[row][column] != reachable[row + 1][column]) {
                        bridges.add(new Edge(true, row + 1, column));
                    }
                }
            }
            if (bridges.isEmpty()) {
                return;
            }
            Edge bridge = bridges.get(random.nextInt(bridges.size()));
            for (Edge edge : bridges) {
                if (edge.equals(edge.mirror(layout))) {
                    bridge = edge;
                }
            }
            bridge.open(layout);
        }
    }

    /** Which cells can be reached from the top-left cell. */
    static boolean[][] reachableFromCorner(MazeLayout layout) {
        final int rows = layout.getRows();
        final int columns = layout.getColumns();
        final boolean[][] reached = new boolean[rows][columns];
        final Deque<int[]> queue = new ArrayDeque<>();
        reached[0][0] = true;
        queue.add(new int[] {0, 0});
        while (!queue.isEmpty()) {
            final int[] cell = queue.poll();
            for (int[] direction : DIRECTIONS) {
                final int row = cell[0] + direction[0];
                final int column = cell[1] + direction[1];
                if (row < 0 || column < 0 || row >= rows || column >= columns || reached[row][column]) {
                    continue;
                }
                if (!Edge.between(cell[0], cell[1], row, column).isWall(layout)) {
                    reached[row][column] = true;
                    queue.add(new int[] {row, column});
                }
            }
        }
        return reached;
    }

    /**
     * Opens inner walls that have a free end (no other wall touches one of their end points), so each opening
     * adds another route but never splits a wall into a floating piece.
     */
    private static void openWallEnds(MazeLayout layout, double loops, Random random) {
        final List<Edge> inner = new ArrayList<>();
        for (int row = 1; row < layout.getRows(); row++) {
            for (int column = 0; column < layout.getColumns(); column++) {
                inner.add(new Edge(true, row, column));
            }
        }
        for (int row = 0; row < layout.getRows(); row++) {
            for (int column = 1; column < layout.getColumns(); column++) {
                inner.add(new Edge(false, row, column));
            }
        }
        int toOpen = (int) Math.round(inner.size() * loops);
        for (int attempt = 0; toOpen > 0 && attempt < 20 * inner.size(); attempt++) {
            final Edge edge = inner.get(random.nextInt(inner.size()));
            if (!edge.isWall(layout) || !hasFreeEnd(layout, edge)) {
                continue;
            }
            edge.open(layout);
            toOpen -= 2;
        }
    }

    private static boolean hasFreeEnd(MazeLayout layout, Edge edge) {
        for (int[] point : edge.ends()) {
            if (wallsAt(layout, point[0], point[1]) == 1) {
                return true;
            }
        }
        return false;
    }

    /** How many walls touch a lattice point (a corner where up to four cells meet). */
    private static int wallsAt(MazeLayout layout, int row, int column) {
        int count = 0;
        if (column > 0 && layout.hasWallAbove(row, column - 1)) {
            count++;
        }
        if (column < layout.getColumns() && layout.hasWallAbove(row, column)) {
            count++;
        }
        if (row > 0 && layout.hasWallLeftOf(row - 1, column)) {
            count++;
        }
        if (row < layout.getRows() && layout.hasWallLeftOf(row, column)) {
            count++;
        }
        return count;
    }
}
