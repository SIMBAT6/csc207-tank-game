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

    /** The top and bottom border of a map 12 cells wide. */
    private static final String BORDER_12_WIDE = "+--+--+--+--+--+--+--+--+--+--+--+--+";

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
                    BORDER_12_WIDE,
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
                    BORDER_12_WIDE
            ),
            // 12 x 8, two small rooms with two doors each
            "twin-bunkers", List.of(
                    BORDER_12_WIDE,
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
                    BORDER_12_WIDE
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

    /**
     * The text of a preset map.
     *
     * @param mapId one of {@link #getMapIds()}
     * @return the map, one string per line, in the {@link MazeLayout} text format
     * @throws IllegalArgumentException if mapId is null or not a preset map
     */
    public static List<String> getLayout(String mapId) {
        if (mapId == null || !LAYOUTS.containsKey(mapId)) {
            throw new IllegalArgumentException("Unknown preset map: " + mapId);
        }
        return LAYOUTS.get(mapId);
    }
}
