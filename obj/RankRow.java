package obj;

/**
 * Represents a row in the ranking table, typically used for top 10 charts.
 */
public class RankRow {
    private final int rank;
    private final String title;
    private final String artist;
    private final String hour;
    private final long streams;


    /**
     * Constructs a chart row with no hour value.
     *
     * @param rank the rank of the song
     * @param title the title of the song
     * @param artist the artist of the song
     * @param streams the number of streams the song has
     */
    public RankRow(int rank, String title, String artist, long streams) {
        this(rank, title, artist, null, streams);
    }

    /* Hourly trend row, with no rank or artist */
    public static RankRow forHour(String hour, String title, long streams) {
        return new RankRow(0, title, null, hour, streams);
    }

    /* Full row; the other constructors leave unused fields empty */
    public RankRow(int rank, String title, String artist, String hour, long streams) {
        this.rank = rank;
        this.title = title;
        this.artist = artist;
        this.hour = hour;
        this.streams = streams;
    }

    /** Returns the position in the chart. */
    public int getRank() {
        return rank;
    }

    /** Returns the song title. */
    public String getTitle() {
        return title;
    }

    /** Returns the artist name, or null for hourly rows. */
    public String getArtist() {
        return artist;
    }

    /** Returns the hour label, or null for chart rows. */
    public String getHour() {
        return hour;
    }

    /** Returns the stream count. */
    public long getStreams() {
        return streams;
    }
}
 