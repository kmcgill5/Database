package repo;
import jdbc.DatabaseConnection;
import jdbc.SqlScripts;
import obj.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;
import java.sql.Date;

import gui.AdminPage;

/**
 * Queries for the Browse Collection page.
 * <p>
 * Matches the schema in {@code Dump.sql}: songs live in {@code song}, and an artist's name comes
 * from either {@code solo_artist} or {@code group}, joined through {@code artist_has_song}.
 */
public class SongRepository {

    private static final String SELECT_SONGS = SqlScripts.load("app_songs_browse.sql");
    private static final String MEMBER_BROWSE_SONGS = SqlScripts.load("member_browse_songs.sql");

    private final DatabaseConnection database;

    /**
     * Creates a repository that reads through the given connection source.
     *
     * @param database the connection provider
     */
    public SongRepository(DatabaseConnection database) {
        this.database = database;
    }

    /**
     * Returns a fixed catalog used in offline mode so the GUI can be tested without the database.
     *
     * @return mock songs
     */
    private static List<Song> mockSongs() {
        List<Song> songs = new ArrayList<Song>();
        songs.add(new Song(0, "Mock Anthem", "The Placeholders", "Rock", "2024-01-15", "https://example.com/mock-anthem"));
        songs.add(new Song(1, "Offline Blues", "Landen & The Idiots", "Blues", "2023-06-02", "https://example.com/offline-blues"));
        songs.add(new Song(2, "No Connection", "Timeout", "Electronic", "2025-03-30", "https://example.com/no-connection"));
        songs.add(new Song(3, "Localhost Lullaby", "The Placeholders", "Folk", "2022-11-11", "https://example.com/localhost-lullaby"));
        songs.add(new Song(4, "3306 Reasons", "Security Group", "Pop", "2026-02-14", "https://example.com/3306-reasons"));
        return songs;
    }

    /**
     * Returns every song in the collection.
     *
     * @return all songs, or mock songs in offline mode
     * @throws SQLException if the database query fails
     */
    public List<Song> getAllSongs() throws SQLException {
        if (database.isOffline()) {
            return mockSongs();
        }

        return query(SELECT_SONGS);
    }

    /**
     * Searches songs by a partial match on the chosen field.
     *
     * @param term the text to look for
     * @param category the field to search: {@code Title}, {@code Artist}, {@code Genre}, or {@code Release Date}
     * @return matching songs
     * @throws SQLException if the database query fails
     */
    public List<Song> search(String term, String category) throws SQLException {
        if (database.isOffline()) {
            return searchMock(term, category);
        }

        return query(SELECT_SONGS + " WHERE " + columnFor(category) + " LIKE ?", "%" + term + "%");
    }

    /**
     * Searches the member catalog, optionally limited to award-winning songs or to songs a member has not streamed.
     * <p>
     * In offline mode the mock songs have no award or stream data, so {@code awardOnly} and
     * {@code notStreamedBy} are ignored and only the text search runs.
     *
     * @param term the text to look for
     * @param category the field to search: {@code All}, {@code Title}, {@code Artist}, {@code Genre}, or {@code Release Date}
     * @param awardOnly true to keep only songs that have won an award
     * @param notStreamedBy a member's user ID to keep only songs that member has not streamed, or {@code null} to skip
     * @return matching songs
     * @throws SQLException if the database query fails
     */
    public List<Song> searchMemberCatalog(String term, String category, boolean awardOnly, Integer notStreamedBy)
            throws SQLException {
        if (database.isOffline()) {
            return searchMock(term, category);
        }

        /* Wrap the member script as a derived table, then apply the text search on its output columns.
           "All" matches the term against every searchable column. song_id is selected because readSong needs it. */
        String where;
        int termCount;
        if ("All".equals(category)) {
            where = "(b.title LIKE ? OR b.album LIKE ? OR b.artist LIKE ? OR b.genre LIKE ? OR b.release LIKE ?)";
            termCount = 5;
        } else {
            where = browseColumnFor(category) + " LIKE ?";
            termCount = 1;
        }
        String sql = "SELECT b.song_id, b.title, b.artist, b.genre, b.release, b.url FROM ("
                + stripTrailingSemicolon(MEMBER_BROWSE_SONGS) + ") b WHERE " + where;

        List<Song> songs = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            /* Artist, album, genre, release from, release to: each is two placeholders, all skipped */
            for (int n = 0; n < 10; n++) {
                statement.setNull(i++, Types.VARCHAR);
            }
            /* award_only: 0 means no filter */
            statement.setInt(i++, awardOnly ? 1 : 0);
            /* not_streamed_by: two placeholders, both NULL to skip or both the member's ID */
            if (notStreamedBy == null) {
                statement.setNull(i++, Types.INTEGER);
                statement.setNull(i++, Types.INTEGER);
            } else {
                statement.setInt(i++, notStreamedBy);
                statement.setInt(i++, notStreamedBy);
            }
            /* Free-text term: skipped inside the script, applied by the outer query instead */
            for (int n = 0; n < 4; n++) {
                statement.setNull(i++, Types.VARCHAR);
            }
            String pattern = "%" + term + "%";
            for (int n = 0; n < termCount; n++) {
                statement.setString(i++, pattern);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    songs.add(readSong(resultSet));
                }
            }
        }

        return songs;
    }

    /**
     * Removes surrounding whitespace and a trailing semicolon so the script can be used inside a subquery.
     *
     * @param sql the SQL script
     * @return the script without a trailing semicolon
     */
    private static String stripTrailingSemicolon(String sql) {
        String trimmed = sql.trim();
        return trimmed.endsWith(";") ? trimmed.substring(0, trimmed.length() - 1) : trimmed;
    }

    /**
     * Returns the column of the wrapped member query that a search category refers to.
     *
     * @param category the search category
     * @return the column expression used in the outer WHERE clause
     */
    private static String browseColumnFor(String category) {
        if (category.equals("Artist"))
            return "b.artist";
        if (category.equals("Genre"))
            return "b.genre";
        if (category.equals("Release Date"))
            return "b.release";
        return "b.title";
    }

    /**
     * Searches the offline catalog with the same partial match used by the database query.
     *
     * @param term the text to look for
     * @param category the field to search
     * @return matching mock songs
     */
    private static List<Song> searchMock(String term, String category) {
        List<Song> matches = new ArrayList<Song>();
        String needle = term == null ? "" : term.toLowerCase();
        for (Song song : mockSongs()) {
            if (matchesCategory(song, needle, category)) {
                matches.add(song);
            }
        }
        return matches;
    }

    /**
     * Checks one song against a search category. "All" checks every searchable field.
     *
     * @param song the song to check
     * @param needle the lower-case text to look for
     * @param category the search category
     * @return true if the song matches
     */
    private static boolean matchesCategory(Song song, String needle, String category) {
        if ("All".equals(category)) {
            for (String field : List.of("Title", "Artist", "Genre", "Release Date")) {
                if (matchesCategory(song, needle, field)) {
                    return true;
                }
            }
            return false;
        }
        String haystack = fieldOf(song, category);
        return haystack != null && haystack.toLowerCase().contains(needle);
    }

    /**
     * Returns the song field that a search category refers to.
     *
     * @param song the song to read from
     * @param category the search category
     * @return the matching field value
     */
    private static String fieldOf(Song song, String category) {
        if (category.equals("Artist"))
            return song.getArtist();
        if (category.equals("Genre"))
            return song.getGenre();
        if (category.equals("Release Date"))
            return song.getReleaseDate();
        return song.getTitle();
    }

    /**
     * Returns the SQL column that a search category refers to.
     *
     * @param category the search category
     * @return the column expression used in the WHERE clause
     */
    private static String columnFor(String category) {
        if (category.equals("Artist"))
            return "IFNULL(sa.name, g.name)";
        if (category.equals("Genre"))
            return "s.genre";
        if (category.equals("Release Date"))
            return "s.release";
        return "s.title";
    }

    /**
     * Runs a song query and maps each row to a {@link Song}.
     *
     * @param sql the SQL statement, with {@code ?} placeholders for parameters
     * @param params values bound to the placeholders in order
     * @return the mapped songs
     * @throws SQLException if the database query fails
     */
    private List<Song> query(String sql, String... params) throws SQLException {
        List<Song> songs = new ArrayList<>();

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                statement.setString(i + 1, params[i]);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    songs.add(readSong(resultSet));
                }
            }
        }

        return songs;
    }

    /**
     * Maps the current row of a result set to a {@link Song}.
     *
     * @param resultSet a result set positioned on a row
     * @return the song for that row
     * @throws SQLException if a column cannot be read
     */
    private static Song readSong(ResultSet resultSet) throws SQLException {
        return new Song(
                resultSet.getInt("song_id"),
                resultSet.getString("title"),
                resultSet.getString("artist"),
                resultSet.getString("genre"),
                resultSet.getString("release"),
                resultSet.getString("url")
        );
    }


    /**
     *  
     * @param songId the id of the song
     * @return the message regarding the song's successful/failed removal
     * @throws SQLException
     */
    public String removeSong(int songId) throws SQLException {
        try (Connection con = database.getConnection(); 
            PreparedStatement statement = con.prepareStatement(SqlScripts.load("admin_song_delete.sql"))) {
            statement.setInt(1, songId);
            requireUpdated(statement.executeUpdate(), "song", songId);
            return "Song removed successfully.";
        } catch (SQLException e) {
            return "Error removing song: " + e.getMessage();
        }
    }
    
    /**
     * Adds a new song, links it to its artist and writer, and stores its generated ID on the song.
     * The song, artist link, and writer link are inserted in one transaction.
     *
     * @param song the song to insert, with {@code albumId} and the artist name set
     * @param writerId the writer to link to the song
     * @throws SQLException if the album ID is missing, the artist name does not match a solo artist or group,
     *         or any insert fails; nothing is saved in that case
     */
    public void addSong(Song song, int writerId) throws SQLException {
        try (Connection con = database.getConnection()) {
            boolean oldAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                insertSong(con, song);
                linkArtist(con, song);
                linkWriter(con, song.getSongId(), writerId);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(oldAutoCommit);
            }
        }
    }

    private static void insertSong(Connection con, Song song) throws SQLException {
        try (PreparedStatement statement = con.prepareStatement(
                SqlScripts.load("admin_song_insert.sql"), Statement.RETURN_GENERATED_KEYS)) {
            bindSong(statement, song);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    song.setSongId(keys.getInt(1));
                }
            }
        }
    }

    private static void linkArtist(Connection con, Song song) throws SQLException {
        int artistId;
        try (PreparedStatement lookup = con.prepareStatement(SqlScripts.load("admin_song_artist_lookup.sql"))) {
            lookup.setString(1, song.getArtist());
            lookup.setString(2, song.getArtist());
            try (ResultSet rows = lookup.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("No solo artist or group named \"" + song.getArtist() + "\"");
                }
                artistId = rows.getInt(1);
            }
        }
        try (PreparedStatement link = con.prepareStatement(SqlScripts.load("admin_song_artist_insert.sql"))) {
            link.setInt(1, artistId);
            link.setInt(2, song.getSongId());
            link.executeUpdate();
        }
    }

    private static void linkWriter(Connection con, int songId, int writerId) throws SQLException {
        try (PreparedStatement statement = con.prepareStatement(SqlScripts.load("admin_song_writer_insert.sql"))) {
            statement.setInt(1, songId);
            statement.setInt(2, writerId);
            statement.executeUpdate();
        }
    }
    
    /**
     * Binds the columns shared by the insert and update scripts, in placeholder order.
     *
     * @param statement the statement to bind
     * @param song the song supplying the values
     * @throws SQLException if binding fails
     */
    private static void bindSong(PreparedStatement statement, Song song) throws SQLException {

        Date date;

        try {
            date = Date.valueOf(song.getReleaseDate());
        } catch (IllegalArgumentException e) {
            throw new SQLException("Invalid release date: " + e.getMessage(), e);
        }
        if (song.getAlbumId() == null) {
            throw new SQLException("Album ID is required for a song");
        }
        statement.setString(1, song.getTitle());
        statement.setDate(2, date);
        statement.setString(3, song.getGenre());
        statement.setTime(4, Time.valueOf(song.getDuration()));
        statement.setString(5, song.getHyperLink());
        statement.setInt(6, song.getAlbumId());
    }

    /* Throws if an update matched no row */
    private static void requireUpdated(int rowsUpdated, String what, int id) throws SQLException {
        if (rowsUpdated == 0) {
            throw new SQLException("No " + what + " found with ID " + id);
        }
    }
    public void addAlbum(String title, String release, String genre, String label) throws SQLException {
        try (Connection con = database.getConnection();
             PreparedStatement statement = con.prepareStatement(SqlScripts.load("admin_album_insert.sql"), Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, title);
            statement.setDate(2, Date.valueOf(release));
            statement.setString(3, genre);
            statement.setString(4, label);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new SQLException("Error adding album: " + e.getMessage(), e);
        }
    }

    public Connection openConnection() throws SQLException {
        return database.getConnection();
    }

    public String removeAlbum(int albumId) throws SQLException {
        try (Connection con = database.getConnection();
             PreparedStatement statement = con.prepareStatement(SqlScripts.load("admin_album_delete.sql"))) {
            statement.setInt(1, albumId);
            requireUpdated(statement.executeUpdate(), "album", albumId);
            return "Album removed successfully.";
        } catch (SQLException e) {
            return "Error removing album: " + e.getMessage();
        }
    }


}



