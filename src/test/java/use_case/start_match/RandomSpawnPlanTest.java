package use_case.start_match;

import entity.Maze;
import entity.Tank;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomSpawnPlanTest {

    @Test
    void tanksNeverStartInAWallOrOnTopOfEachOther() {
        for (String id : PresetMaps.getMapIds()) {
            Maze maze = MazeLayout.parse(PresetMaps.getLayout(id)).toMaze();
            RandomSpawnPlan plan = new RandomSpawnPlan(maze, new Random(3));
            for (int i = 0; i < 300; i++) {
                double[][] spawns = plan.nextSpawns();
                for (double[] spawn : spawns) {
                    assertFalse(maze.blocksCircle(spawn[0], spawn[1], Tank.DEFAULT_RADIUS), id + " spawns in a wall");
                    assertTrue(maze.contains(spawn[0], spawn[1]), id + " spawns outside the maze");
                    assertTrue(spawn[2] >= 0 && spawn[2] < 2 * Math.PI);
                }
                double apart = Math.hypot(spawns[0][0] - spawns[1][0], spawns[0][1] - spawns[1][1]);
                assertTrue(apart >= 2 * Tank.DEFAULT_RADIUS, id + ": tanks start on top of each other");
            }
        }
    }

    @Test
    void spawnsCanBeAnywhereAndCloseTogether() {
        Maze maze = MazeLayout.parse(PresetMaps.getLayout("open-yard")).toMaze();
        RandomSpawnPlan plan = new RandomSpawnPlan(maze, new Random(5));
        double closest = Double.MAX_VALUE;
        boolean offCentreAngle = false;
        for (int i = 0; i < 2000; i++) {
            double[][] spawns = plan.nextSpawns();
            closest = Math.min(closest, Math.hypot(spawns[0][0] - spawns[1][0], spawns[0][1] - spawns[1][1]));
            offCentreAngle |= spawns[0][2] % (Math.PI / 2) > 0.1;
        }
        assertTrue(closest < 4 * Tank.DEFAULT_RADIUS, "tanks never started close together");
        assertTrue(offCentreAngle, "angles are not random");
    }

    @Test
    void theSameSeedGivesTheSameSpawns() {
        Maze maze = MazeLayout.parse(PresetMaps.getLayout("switchback")).toMaze();
        double[][] first = new RandomSpawnPlan(maze, new Random(9)).nextSpawns();
        double[][] second = new RandomSpawnPlan(maze, new Random(9)).nextSpawns();
        for (int tank = 0; tank < 2; tank++) {
            for (int i = 0; i < 3; i++) {
                assertEquals(first[tank][i], second[tank][i]);
            }
        }
    }
}
