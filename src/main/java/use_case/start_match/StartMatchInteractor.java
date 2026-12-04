package use_case.start_match;

import entity.Match;
import entity.Maze;
import entity.Player;
import entity.Tank;
import use_case.session.CurrentPlayerDataAccessInterface;

import java.util.List;

public final class StartMatchInteractor implements StartMatchInputBoundary {
    private final CurrentPlayerDataAccessInterface currentPlayers;
    private final StartMatchOutputBoundary presenter;

    public StartMatchInteractor(CurrentPlayerDataAccessInterface currentPlayers,
                                StartMatchOutputBoundary presenter) {
        this.currentPlayers = currentPlayers;
        this.presenter = presenter;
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
            layout = RandomMaze.generate();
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
        Tank tank1 = new Tank(Match.PLAYER_1, spawn1[0], spawn1[1], 0);
        Tank tank2 = new Tank(Match.PLAYER_2, spawn2[0], spawn2[1], Math.PI);

        Match match = new Match(playerForSide(Match.PLAYER_1),
                playerForSide(Match.PLAYER_2), maze, tank1, tank2);
        match.setWinsToWin(format.getWinsToWin());
        return match;
    }

    private Player playerForSide(int side) {
        return currentPlayers.findBySide(side)
                .orElseGet(() -> new Player("Guest " + side, true, 0, 0));
    }
}