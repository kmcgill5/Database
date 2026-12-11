package obj;

/**
 * A single play of a song, with the time it happened.
 */
public class Stream {
    private Song song;
    private String timestamp;

    /* Creates a stream record for a song and its timestamp */
    public Stream(Song song, String timestamp) {
        this.song = song;
        this.timestamp = timestamp;
    }

    /** Returns the song that was played. */
    public Song getSong() {
        return song;
    }

    /**
     * Read by name through the user info table's songName column.
     *
     * @return the title of the song
     */
    public String getSongName() {
        return song.getTitle();
    }

    /** Returns when the song was played, as text. */
    public String getTimestamp() {
        return timestamp;
    }
}