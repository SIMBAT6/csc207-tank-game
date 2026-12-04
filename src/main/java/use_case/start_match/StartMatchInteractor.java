package use_case.start_match;

import entity.Match;
import entity.Maze;
import entity.Player;
import entity.Tank;
import use_case.session.CurrentPlayerDataAccessInterface;

import java.util.List;
import java.util.Random;

public final class StartMatchInteractor implements StartMatchInputBoundary {
    private final CurrentPlayerDataAccessInterface currentPlayers;
    private final StartMatchSettingsDataAccessInterface settings;
    private final StartMatchOutputBoundary presenter;
    private final Random random;

    public StartMatchInteractor(CurrentPlayerDataAccessInterface currentPlayers,
                                StartMatchSettingsDataAccessInterface settings,
                                StartMatchOutputBoundary presenter) {
        this(currentPlayers, settings, presenter, new Random());
    }

    StartMatchInteractor(CurrentPlayerDataAccessInterface currentPlayers,
                         StartMatchSettingsDataAccessInterface settings,
                         StartMatchOutputBoundary presenter, Random random) {
        this.currentPlayers = currentPlayers;
        this.settings = settings;
        this.presenter = presenter;
        this.random = random;
    }

    @Override
    public void execute(StartMatchInputData inputData) {
        if (inputData.getMatchFormat() == null) {
            presenter.presentError("Choose a match format.");
            return;
        }

        String mapId = inputData.getMapId();
        List<String> layout;

        if (PresetMaps.RANDOM.equals(mapId)) {
            layout = RandomMaze.generate(random);
        } else if (mapId != null && PresetMaps.getMapIds().contains(mapId)) {
            layout = PresetMaps.getLayout(mapId);
        } else {
            presenter.presentError("Choose a map.");
            return;
        }

        Match match = createMatch(layout, inputData.getMatchFormat());
        presenter.presentSuccess(match);
    }

    private Match createMatch(List<String> lines, MatchFormat format) {
        MazeLayout layout = MazeLayout.parse(lines);
        Maze maze = layout.toMaze();
        double[] spawn1 = layout.centreOf(layout.getSpawn1());
        double[] spawn2 = layout.centreOf(layout.getSpawn2());
        double[][] spawns = {{spawn1[0], spawn1[1], 0}, {spawn2[0], spawn2[1], Math.PI}};
        RandomSpawnPlan spawnPlan = null;
        if (settings.getSettings().isRandomSpawns()) {
            // Custom rule: random places, picked again every round.
            spawnPlan = new RandomSpawnPlan(maze, random);
            spawns = spawnPlan.nextSpawns();
        }
        Tank tank1 = new Tank(Match.PLAYER_1, spawns[0][0], spawns[0][1], spawns[0][2]);
        Tank tank2 = new Tank(Match.PLAYER_2, spawns[1][0], spawns[1][1], spawns[1][2]);

        Match match = new Match(playerForSide(Match.PLAYER_1),
                playerForSide(Match.PLAYER_2), maze, tank1, tank2);
        match.setWinsToWin(format.getWinsToWin());
        match.setSpawnPlan(spawnPlan);
        return match;
    }

    private Player playerForSide(int side) {
        return currentPlayers.findBySide(side)
                .orElseGet(() -> new Player("Guest " + side, true, 0, 0));
    }
}