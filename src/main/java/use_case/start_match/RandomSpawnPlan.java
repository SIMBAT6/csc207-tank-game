package use_case.start_match;

import java.util.Random;

import entity.Maze;
import entity.SpawnPlan;
import entity.Tank;

/**
 * Random spawn positions (a Custom rule): each round both tanks start anywhere in the maze, facing any
 * direction. A spot is only used if the tank there overlaps no wall, and the two tanks never start on top of
 * each other (they may start right next to each other).
 */
final class RandomSpawnPlan implements SpawnPlan {
    private final Maze maze;
    private final Random random;

    RandomSpawnPlan(Maze maze, Random random) {
        this.maze = maze;
        this.random = random;
    }

    @Override
    public double[][] nextSpawns() {
        final double[] first = randomSpot();
        double[] second = randomSpot();
        while (Math.hypot(first[0] - second[0], first[1] - second[1]) < 2 * Tank.DEFAULT_RADIUS) {
            second = randomSpot();
        }
        return new double[][] {first, second};
    }

    /**
     * A random point where a tank overlaps no wall, and a random angle.
     *
     * @return {x, y, angle}, in pixels and radians
     */
    private double[] randomSpot() {
        double x;
        double y;
        do {
            x = random.nextDouble() * maze.getWidth();
            y = random.nextDouble() * maze.getHeight();
        } while (maze.blocksCircle(x, y, Tank.DEFAULT_RADIUS));
        return new double[] {x, y, random.nextDouble() * 2 * Math.PI};
    }
}
