package obj;

/**
 * Represents a song in the music catalog.
 */
public class Song {
    private String title;
    private String artist;
    private String genre;
    private String releaseDate;
    private String hyperLink;
    private Integer songId;
    private Integer albumId;
    private String duration;

    /**
     * Constructs a new Song with the specified attributes.
     *
     * @param songId the id of the song
     * @param title the title of the song
     * @param artist the artist of the song
     * @param genre the genre of the song
     * @param releaseDate the release date of the song
     * @param hyperLink the hyperlink to the song
     */
    public Song(Integer songId, String title, String artist, String genre, String releaseDate, String hyperLink) {
        this.songId = songId;
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.releaseDate = releaseDate;
        this.hyperLink = hyperLink;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getGenre() {
        return genre;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public String getHyperLink() {
        return hyperLink;
    }

    /**
     * Returns the database ID of the song, or {@code null} if it has not been saved yet.
     *
     * @return the song ID
     */
    public Integer getSongId() {
        return songId;
    }

    /**
     * Sets the database ID of the song.
     *
     * @param songId the song ID
     */
    public void setSongId(Integer songId) {
        this.songId = songId;
    }

    /**
     * Returns the ID of the album the song belongs to.
     *
     * @return the album ID
     */
    public Integer getAlbumId() {
        return albumId;
    }

    /**
     * Sets the ID of the album the song belongs to.
     *
     * @param albumId the album ID
     */
    public void setAlbumId(Integer albumId) {
        this.albumId = albumId;
    }

    /**
     * Returns the duration of the song in {@code HH:mm:ss} format.
     *
     * @return the duration
     */
    public String getDuration() {
        return duration;
    }

    /**
     * Sets the duration of the song in {@code HH:mm:ss} format.
     *
     * @param duration the duration
     */
    public void setDuration(String duration) {
        this.duration = duration;
    }
}