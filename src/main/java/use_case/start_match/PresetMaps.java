package use_case.start_match;

import java.util.List;
import java.util.Map;

/**
 * The preset maps, in the {@link MazeLayout} text format: {@code '|'} and {@code "--"} are walls on the cell
 * edges, {@code 1} and {@code 2} are the spawn points. Every map is the same after turning it 180 degrees,
 * so both players start in the same position from opposite corners.
 */
public final class PresetMaps {
    public static final String RANDOM = "random";

    private static final List<String> MAP_IDS = List.of(
            "open-yard", "switchback", "broken-ring", "twin-bunkers", "crossroads");

    private static final Map<String, List<String>> LAYOUTS = Map.of(
            // 9 x 6, wide corridors and few walls
            "open-yard", List.of(
                    "+--+--+--+--+--+--+--+--+--+",
                    "| 1|                       |",
                    "+  +  +  +  +  +  +  +  +  +",
                    "|  |           |           |",
                    "+  +--+--+--+--+  +  +  +  +",
                    "|                          |",
                    "+--+--+--+  +  +  +--+--+--+",
                    "|                          |",
                    "+  +  +  +  +--+--+--+--+  +",
                    "|           |           |  |",
                    "+  +  +  +  +  +  +  +  +  +",
                    "|                       | 2|",
                    "+--+--+--+--+--+--+--+--+--+"
            ),
            // 10 x 7, long winding corridors
            "switchback", List.of(
                    "+--+--+--+--+--+--+--+--+--+--+",
                    "| 1|           |              |",
                    "+  +--+  +  +  +  +--+--+  +  +",
                    "|     |        |  |           |",
                    "+  +  +  +--+  +  +  +--+--+  +",
                    "|     |  |  |  |  |  |     |  |",
                    "+  +  +  +  +  +--+  +  +  +--+",
                    "|     |  |           |  |     |",
                    "+--+  +  +  +--+  +  +  +  +  +",
                    "|  |     |  |  |  |  |  |     |",
                    "+  +--+--+  +  +  +--+  +  +  +",
                    "|           |  |        |     |",
                    "+  +  +--+--+  +  +  +  +--+  +",
                    "|              |           | 2|",
                    "+--+--+--+--+--+--+--+--+--+--+"
            ),
            // 12 x 8, an open arena in the middle behind a ring wall with four doors
            "broken-ring", List.of(
                    "+--+--+--+--+--+--+--+--+--+--+--+--+",
                    "| 1|                                |",
                    "+  +  +  +  +  +  +  +  +  +  +  +  +",
                    "|  |           |  |                 |",
                    "+  +--+  +--+--+  +--+--+--+  +  +  +",
                    "|     |  |                 |        |",
                    "+--+  +--+  +  +  +  +  +  +  +  +  +",
                    "|  |                       |        |",
                    "+  +--+--+  +  +  +  +  +  +--+--+  +",
                    "|        |                       |  |",
                    "+  +  +  +  +  +  +  +  +  +--+  +--+",
                    "|        |                 |  |     |",
                    "+  +  +  +--+--+--+  +--+--+  +--+  +",
                    "|                 |  |           |  |",
                    "+  +  +  +  +  +  +  +  +  +  +  +  +",
                    "|                                | 2|",
                    "+--+--+--+--+--+--+--+--+--+--+--+--+"
            ),
            // 12 x 8, two small rooms with two doors each
            "twin-bunkers", List.of(
                    "+--+--+--+--+--+--+--+--+--+--+--+--+",
                    "| 1|              |                 |",
                    "+  +  +--+--+--+  +  +  +  +  +  +  +",
                    "|     |        |  |                 |",
                    "+  +  +  +  +  +  +--+--+--+  +  +  +",
                    "|     |        |           |  |     |",
                    "+--+--+  +  +  +  +  +  +  +--+  +  +",
                    "|     |        |                    |",
                    "+  +  +--+  +--+  +  +--+  +--+  +  +",
                    "|                    |        |     |",
                    "+  +  +--+  +  +  +  +  +  +  +--+--+",
                    "|     |  |           |        |     |",
                    "+  +  +  +--+--+--+  +  +  +  +  +  +",
                    "|                 |  |        |     |",
                    "+  +  +  +  +  +  +  +--+--+--+  +  +",
                    "|                 |              | 2|",
                    "+--+--+--+--+--+--+--+--+--+--+--+--+"
            ),
            // 13 x 9, a dense maze crossed by two long corridors
            "crossroads", List.of(
                    "+--+--+--+--+--+--+--+--+--+--+--+--+--+",
                    "| 1|  |              |           |     |",
                    "+  +  +  +  +  +  +  +  +  +  +  +--+  +",
                    "|  |                 |        |        |",
                    "+  +  +--+  +--+--+  +--+  +  +--+--+  +",
                    "|  |  |     |     |     |           |  |",
                    "+  +--+  +--+--+  +  +  +--+--+  +  +  +",
                    "|        |              |           |  |",
                    "+--+--+--+--+  +  +  +--+--+  +  +  +  +",
                    "|  |                                |  |",
                    "+  +  +  +  +--+--+  +  +  +--+--+--+--+",
                    "|  |           |              |        |",
                    "+  +  +  +--+--+  +  +  +--+--+  +--+  +",
                    "|  |           |     |     |     |  |  |",
                    "+  +--+--+  +  +--+  +--+--+  +--+  +  +",
                    "|        |        |                 |  |",
                    "+  +--+  +  +  +  +  +  +  +  +  +  +  +",
                    "|     |           |              |  | 2|",
                    "+--+--+--+--+--+--+--+--+--+--+--+--+--+"
            )
    );

    private PresetMaps() {
    }

    public static List<String> getMapIds() {
        return MAP_IDS;
    }

    public static List<String> getLayout(String mapId) {
        List<String> layout = mapId == null ? null : LAYOUTS.get(mapId);
        if (layout == null) {
            throw new IllegalArgumentException("Unknown preset map: " + mapId);
        }
        return layout;
    }
}
