package repo;
import jdbc.DatabaseConnection;
import jdbc.SqlScripts;
// row type returned by the admin report queries (lives in obj)
import obj.RankRow;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Runs stream queries: recording plays, streaming history, and admin rankings. */
public class StreamRepository {

    private static final String INSERT_STREAM = SqlScripts.load("app_stream_insert.sql");
    private static final String INCREMENT_SONG_STREAMS = SqlScripts.load("app_song_increment_streams.sql");
    private static final String TOP_SONGS_LAST_MONTH = SqlScripts.load("app_top_songs_last_month.sql");
    private static final String TOP_ARTISTS = SqlScripts.load("app_top_artists.sql");
    private static final String MEMBERS_STREAM_BY_SONG = SqlScripts.load("admin_members_by_song.sql");
    private static final String MEMBERS_24H_STREAM = SqlScripts.load("admin_hourly_streams_24h.sql");
    private static final String USER_STREAM_HISTORY = SqlScripts.load("app_user_stream_history.sql");
    private static final String MEMBER_TOP_ARTISTS = SqlScripts.load("member_top_artists.sql");

    private final DatabaseConnection database;

    public StreamRepository(DatabaseConnection database) {
        this.database = database;
    }

    /**
     * Records a stream for a user and updates the song's total streams.
     *
     * @param userId the ID of the user who played the song
     * @param songId the ID of the song that was played
     * @throws SQLException if the database operations fail
     */
    public void recordStream(int userId, int songId) throws SQLException {
        Connection con = database.getConnection();
        try {
            /* The stream row and the total update commit together, or neither does */
            con.setAutoCommit(false);
            try {
                insertStreamRow(con, userId, songId);
                incrementSongTotal(con, songId);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } finally {
            con.close();
        }
    }

    /**
     * Inserts one row into the stream table.
     *
     * @param con the open connection, inside a transaction
     * @param userId the user who played the song
     * @param songId the song that was played
     * @throws SQLException if the insert fails
     */
    private static void insertStreamRow(Connection con, int userId, int songId) throws SQLException {
        try (PreparedStatement insert = con.prepareStatement(INSERT_STREAM)) {
            insert.setInt(1, userId);
            insert.setInt(2, songId);
            insert.executeUpdate();
        }
    }

    /**
     * Adds one to the stream total of a song.
     *
     * @param con the open connection, inside a transaction
     * @param songId the song to update
     * @throws SQLException if the update fails
     */
    private static void incrementSongTotal(Connection con, int songId) throws SQLException {
        try (PreparedStatement bump = con.prepareStatement(INCREMENT_SONG_STREAMS)) {
            bump.setInt(1, songId);
            bump.executeUpdate();
        }
    }

    // Seths query #1: top ten songs by streams in last month
    public List<RankRow> getTopSongsLastMonth() throws SQLException {
        return queryRankings(TOP_SONGS_LAST_MONTH, true);
    }
    // Seths query #2: artists ranked by total streams
    public List<RankRow> getTopArtists() throws SQLException {
        return queryRankings(TOP_ARTISTS, false);
    }
    // Peach's query #1: members who streamed songs, optionally filtered by a title fragment (null or blank = all songs)
    public List<RankRow> getMembersWhoStreamedSong(String titleFilter) throws SQLException {
        String filter = (titleFilter == null || titleFilter.isBlank()) ? null : titleFilter.trim();
        List<RankRow> rows = new ArrayList<>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(MEMBERS_STREAM_BY_SONG)) {
            ps.setString(1, filter);
            ps.setString(2, filter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new RankRow(rows.size() + 1,
                            rs.getString("title"),
                            rs.getString("username"),
                            rs.getLong("plays")));
                }
            }
        }
        return rows;
    }
    // Peach's query #2: hourly streaming trend in the past 24 hours for a particular song
    public List<RankRow> getHourlyStreamingTrend() throws SQLException {
        List<RankRow> rows = new ArrayList<>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(MEMBERS_24H_STREAM);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(RankRow.forHour(
                        rs.getString("hour"),
                        rs.getString("title"),
                        rs.getLong("plays")));
            }
        }
        return rows;
    }

    public List<RankRow> getMemberTopArtists(int userId) throws SQLException {
        List<RankRow> rows = new ArrayList<>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(MEMBER_TOP_ARTISTS)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new RankRow(rows.size() + 1,
                            null,
                            rs.getString("artist"),
                            rs.getLong("streams")));
                }
            }
        }
        return rows;
    }

    // returns the users streaming history.
    public List<RankRow> getStreamHistory(int userId) throws SQLException {
        List<RankRow> rows = new ArrayList<>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(USER_STREAM_HISTORY)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new RankRow(rows.size() + 1,
                            rs.getString("title"),
                            rs.getString("artist"),
                            rs.getString("played_at"),
                            rs.getLong("position_sec")));
                }
            }
        }
        return rows;
    }


    /**
     * Runs a ranking query and maps each row to a {@link RankRow} numbered from 1.
     *
     * @param sql the ranking query
     * @param includeTitle whether to read the {@code title} column
     * @return the ranked rows
     * @throws SQLException if the database query fails
     */
    private List<RankRow> queryRankings(String sql, boolean includeTitle) throws SQLException {
        List<RankRow> rows = new ArrayList<RankRow>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new RankRow(rows.size() + 1,
                        includeTitle ? rs.getString("title") : null,
                        rs.getString("artist"),
                        rs.getLong("plays")));
            }
        }
        return rows;
    }




}