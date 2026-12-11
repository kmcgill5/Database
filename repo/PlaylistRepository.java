package repo;

import jdbc.DatabaseConnection;
import jdbc.SqlScripts;
import obj.Playlist;
import obj.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Queries for the Playlists page.
 * <p>
 * Matches the schema in {@code Dump.sql}: playlists live in {@code playlist}, their songs in
 * {@code playlist_contains}, and each song's artist is joined the same way as in {@code SongRepository}.
 */
public class PlaylistRepository {

    private static final String COUNT_PLAYLISTS = SqlScripts.load("app_playlist_count.sql");
    private static final String SELECT_PLAYLISTS_NAMES = SqlScripts.load("member_playlists_names.sql");
    private static final String SELECT_PLAYLIST_SONGS = SqlScripts.load("app_playlists_with_songs.sql");
    private static final String INSERT_PLAYLIST = SqlScripts.load("app_playlist_insert.sql");
    private static final String DELETE_PLAYLIST = SqlScripts.load("app_playlist_delete.sql");
    private static final String INSERT_SONG = SqlScripts.load("app_user_insert_song_playlist.sql");
    private static final String REMOVE_SONG = SqlScripts.load("app_user_remove_song_playlist.sql");

    private static DatabaseConnection database;

    /**
     * Creates a repository that reads through the given connection source.
     *
     * @param database the connection provider
     */
    public PlaylistRepository(DatabaseConnection databaseConnection) {
        database = databaseConnection;
    }

    /**
     * Returns the number of playlists owned by a user.
     *
     * @param userId the owner's user ID
     * @return the playlist count for that user
     * @throws SQLException if the database query fails
     */
    public int getPlaylistCount(int userId) throws SQLException {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_PLAYLISTS)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    /**
     * Creates a new, empty playlist for a user. The creation time is set by the database.
     *
     * @param userId the owner's user ID
     * @param name the playlist name, at most 45 characters
     * @throws SQLException if the database insert fails
     */
    public void createPlaylist(int userId, String name) throws SQLException {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_PLAYLIST)) {
            statement.setInt(1, userId);
            statement.setString(2, name);
            statement.executeUpdate();
        }
    }

    /**
     * Deletes a playlist for a user.
     *
     * @param playlistId the playlist's ID
     */
    public static void deletePlaylist(int playlistId) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_PLAYLIST)) {
            statement.setInt(1, playlistId);
            statement.executeUpdate();
        } catch (SQLException e) {}
    }
    
    /**
     * Returns one page of a user's playlists with their songs.
     *
     * @param userId the owner's user ID
     * @param offset how many playlists to skip
     * @param limit how many playlists to return
     * @return the playlists on the page, in playlist ID order
     * @throws SQLException if the database query fails
     */
    public static List<Playlist> getPlaylistPage(int userId, int offset, int limit) throws SQLException {
        Map<Integer, Playlist> playlists = new LinkedHashMap<>();

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_PLAYLIST_SONGS)) {
            statement.setInt(1, userId);
            statement.setInt(2, limit);
            statement.setInt(3, offset);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int playlistId = resultSet.getInt("playlist_id");
                    Playlist playlist = playlists.get(playlistId);
                    if (playlist == null) {
                        // If the playlist is not yet in the map, create a new one
                        playlist = readPlaylistHeader(resultSet, playlistId);
                        playlists.put(playlistId, playlist);
                    }
                    addSongFromRow(playlist, resultSet);
                }
            }
        }

        return new ArrayList<>(playlists.values());
    }

    /**
     * Builds an empty playlist from the playlist columns of the current row.
     *
     * @param resultSet a result set positioned on a row
     * @param playlistId the ID of the playlist on that row
     * @return a playlist with no songs yet
     * @throws SQLException if a column cannot be read
     */
    private static Playlist readPlaylistHeader(ResultSet resultSet, int playlistId) throws SQLException {
        return new Playlist(resultSet.getString("name"), playlistId,
                resultSet.getInt("user_id"), resultSet.getString("created"), new ArrayList<>());
    }

    /**
     * Adds the song on the current row to the playlist, if the row has one.
     *
     * @param playlist the playlist to add to
     * @param resultSet a result set positioned on a row
     * @throws SQLException if a column cannot be read
     */
    private static void addSongFromRow(Playlist playlist, ResultSet resultSet) throws SQLException {
        String title = resultSet.getString("title");
        if (title != null) { // empty playlists come back with no song columns
            playlist.addSong(readSong(resultSet));
        }
    }

    /**
     * Updates the song in a playlist
     *
     * @param userId the owner's user ID
     * @param playlistId the playlist's ID
     * @param songId the song's ID
     * @param add specifies adding or removing the song
     */
    public static void changePlaylist(int userId, int playlistId, int songId, boolean add) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(add ? INSERT_SONG : REMOVE_SONG)) {
            statement.setInt(1, playlistId);
            statement.setInt(2, songId);
            statement.executeUpdate();
        } catch (SQLException e) {}
    }

    /**
     * Maps the current row of a result set to a {@link Song}.
     *
     * @param resultSet a result set positioned on a row
     * @return the song for that row
     * @throws SQLException if a column cannot be read
     */
    private static Song readSong(ResultSet resultSet) throws SQLException {
        return new Song(resultSet.getInt("song_id"), resultSet.getString("title"), resultSet.getString("artist"), resultSet.getString("genre"),
                resultSet.getString("release"), resultSet.getString("url"));
    }
}
