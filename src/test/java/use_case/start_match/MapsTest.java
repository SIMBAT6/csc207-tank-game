package use_case.start_match;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapsTest {

    @Test
    void everyPresetMapIsPlayable() {
        for (String id : PresetMaps.getMapIds()) {
            MapChecks.assertPlayable(MazeLayout.parse(PresetMaps.getLayout(id)), id);
        }
    }

    @Test
    void presetMapsComeInDifferentSizes() {
        Set<Integer> sizes = new HashSet<>();
        for (String id : PresetMaps.getMapIds()) {
            sizes.add(MazeLayout.parse(PresetMaps.getLayout(id)).cellSize());
        }
        assertTrue(sizes.size() >= 3);
    }

    @Test
    void randomMapsArePlayable() {
        for (int seed = 0; seed < 200; seed++) {
            MapChecks.assertPlayable(MazeLayout.parse(RandomMaze.generate(new Random(seed))), "random seed " + seed);
        }
    }

    @Test
    void randomMapsHaveLoopsAndUseEverySize() {
        Set<Integer> rows = new HashSet<>();
        for (int seed = 0; seed < 60; seed++) {
            MazeLayout layout = MazeLayout.parse(RandomMaze.generate(new Random(seed)));
            rows.add(layout.getRows());
            int cells = layout.getRows() * layout.getColumns();
            // A maze without loops has exactly cells - 1 openings; loops add more.
            assertTrue(openings(layout) > cells - 1, "seed " + seed + " has no loops");
        }
        assertEquals(RandomMaze.SIZES.length, rows.size());
    }

    @Test
    void theSameSeedGivesTheSameMap() {
        List<String> first = RandomMaze.generate(new Random(42));
        assertEquals(first, RandomMaze.generate(new Random(42)));
    }

    private static int openings(MazeLayout layout) {
        int count = 0;
        for (int row = 1; row < layout.getRows(); row++) {
            for (int column = 0; column < layout.getColumns(); column++) {
                count += layout.hasWallAbove(row, column) ? 0 : 1;
            }
        }
        for (int row = 0; row < layout.getRows(); row++) {
            for (int column = 1; column < layout.getColumns(); column++) {
                count += layout.hasWallLeftOf(row, column) ? 0 : 1;
            }
        }
        return count;
    }
}
