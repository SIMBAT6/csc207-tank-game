package data_access;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.json.JSONException;
import org.json.JSONObject;

import entity.Player;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import use_case.DataAccessException;
import use_case.end_round.EndRoundStatsDataAccessInterface;
import use_case.view_leaderboard.ViewLeaderboardDataAccessInterface;

/**
 * Saves and loads every player's win/loss record through the CSC207 account API
 * (the same API as the course's DBUserDataAccessObject).
 *
 * <p>The API cannot list all users, so all records live in the "info" JSON of one shared
 * leaderboard account: {@code {"players": {"alice": {"wins": 3, "losses": 1}, ...}}}.
 * The account is created the first time a result is saved.</p>
 */
public class DBPlayerStatsDataAccessObject implements EndRoundStatsDataAccessInterface,
        ViewLeaderboardDataAccessInterface {
    public static final String API_URL = "https://csc207-20269-vm.teach.cs.toronto.edu";
    public static final String LEADERBOARD_ACCOUNT = "ricochet-tanks-leaderboard";
    private static final String LEADERBOARD_PASSWORD = "ricochet-tanks-207";

    private static final int SUCCESS_CODE = 200;
    private static final int NOT_FOUND_CODE = 404;
    private static final MediaType JSON = MediaType.parse("application/json");
    private static final String STATUS_CODE = "status_code";
    private static final String MESSAGE = "message";
    private static final String PLAYERS = "players";
    private static final String WINS = "wins";
    private static final String LOSSES = "losses";
    private static final int CONNECT_TIMEOUT_SECONDS = 3;
    private static final int READ_WRITE_TIMEOUT_SECONDS = 5;

    /** Short timeouts, so an unreachable server is reported within seconds (OkHttp waits 10 s by default). */
    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(READ_WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build();
    private final String apiUrl;
    private final String account;
    private final String password;

    public DBPlayerStatsDataAccessObject() {
        this(API_URL, LEADERBOARD_ACCOUNT, LEADERBOARD_PASSWORD);
    }

    /**
     * Creates a data access object for the given account API and shared account.
     *
     * @param apiUrl   base URL of the account API
     * @param account  the shared account that holds every record
     * @param password that account's password
     */
    public DBPlayerStatsDataAccessObject(String apiUrl, String account, String password) {
        this.apiUrl = apiUrl;
        this.account = account;
        this.password = password;
    }

    /**
     * Synchronized: each round's results are saved on a background thread, and every save reads, changes and
     * writes the whole record, so a slow save must finish before the next round's save starts.
     */
    @Override
    public synchronized void recordResult(String username, boolean won) throws DataAccessException {
        try {
            final JSONObject players = loadPlayers();
            final JSONObject oldRecord = players.optJSONObject(username);
            int wins = 0;
            int losses = 0;
            if (oldRecord != null) {
                wins = oldRecord.optInt(WINS);
                losses = oldRecord.optInt(LOSSES);
            }
            if (won) {
                wins++;
            }
            else {
                losses++;
            }
            final JSONObject updated = new JSONObject();
            updated.put(WINS, wins);
            updated.put(LOSSES, losses);
            players.put(username, updated);
            savePlayers(players);
        }
        catch (JSONException ex) {
            throw new DataAccessException("unexpected reply from the account server", ex);
        }
    }

    @Override
    public List<Player> getAllPlayers() throws DataAccessException {
        try {
            final JSONObject players = loadPlayers();
            final List<Player> result = new ArrayList<>();
            for (String username : players.keySet()) {
                final JSONObject playerRecord = players.getJSONObject(username);
                result.add(new Player(username, false, playerRecord.optInt(WINS),
                        playerRecord.optInt(LOSSES)));
            }
            return result;
        }
        catch (JSONException ex) {
            throw new DataAccessException("unexpected reply from the account server", ex);
        }
    }

    /**
     * Reads the "players" object from the leaderboard account, creating the account if needed.
     *
     * @return the "players" object (empty when nothing has been saved yet)
     * @throws DataAccessException if the account server cannot be reached or replies with an error
     */
    private JSONObject loadPlayers() throws DataAccessException {
        final Request request = new Request.Builder()
                .url(apiUrl + "/user?username=" + account)
                .build();
        final JSONObject body = call(request);
        final int status = body.getInt(STATUS_CODE);
        JSONObject players = new JSONObject();
        if (status == NOT_FOUND_CODE) {
            createAccount();
        }
        else if (status != SUCCESS_CODE) {
            throw new DataAccessException(body.optString(MESSAGE, "status " + status));
        }
        else {
            final JSONObject info = body.getJSONObject("user").optJSONObject("info");
            if (info != null && info.optJSONObject(PLAYERS) != null) {
                players = info.getJSONObject(PLAYERS);
            }
        }
        return players;
    }

    private void savePlayers(JSONObject players) throws DataAccessException {
        final JSONObject info = new JSONObject();
        info.put(PLAYERS, players);
        final JSONObject requestBody = new JSONObject();
        requestBody.put("username", account);
        requestBody.put("password", password);
        requestBody.put("info", info);
        final Request request = new Request.Builder()
                .url(apiUrl + "/modifyUserInfo")
                .put(RequestBody.create(requestBody.toString(), JSON))
                .build();
        expectSuccess(call(request));
    }

    private void createAccount() throws DataAccessException {
        final JSONObject requestBody = new JSONObject();
        requestBody.put("username", account);
        requestBody.put("password", password);
        final Request request = new Request.Builder()
                .url(apiUrl + "/user")
                .post(RequestBody.create(requestBody.toString(), JSON))
                .build();
        expectSuccess(call(request));
    }

    private JSONObject call(Request request) throws DataAccessException {
        try (Response response = client.newCall(request).execute()) {
            return new JSONObject(response.body().string());
        }
        catch (IOException | JSONException ex) {
            throw new DataAccessException("could not reach the account server", ex);
        }
    }

    private static void expectSuccess(JSONObject body) throws DataAccessException {
        if (body.getInt(STATUS_CODE) != SUCCESS_CODE) {
            throw new DataAccessException(body.optString(MESSAGE, "status " + body.getInt(STATUS_CODE)));
        }
    }
}
