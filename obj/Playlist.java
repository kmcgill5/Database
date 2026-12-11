package obj;
import java.util.ArrayList;
import java.util.List;

/**
 * A named list of songs owned by a user.
 */
public class Playlist {
    /**
     * The name of the playlist.
     */
    private String name;
    /**
     * The unique identifier of the playlist.
     */
    private int id;
    /**
     * The ID of the user who created the playlist.
     */
    private int creatorId;
    /**
     * The date the playlist was created.
     */
    private String dateCreated;
    /**
     * The list of songs in the playlist.
     */
    private List<Song> songs;

    /**
     * Constructs a new playlist with the specified attributes.
     *
     * @param name the name of the playlist
     * @param id the unique identifier of the playlist
     * @param creatorId the ID of the user who created the playlist
     * @param dateCreated the date the playlist was created
     * @param songs the list of songs in the playlist
     */
    public Playlist(String name, int id, int creatorId, String dateCreated, List<Song> songs) {
        this.name = name;
        this.id = id;
        this.creatorId = creatorId;
        this.dateCreated = dateCreated;
        this.songs = songs != null ? songs : new ArrayList<>();
    }

    /** Returns the playlist name. */
    public String getName() {
        return name;
    }

    /** Returns the playlist ID. */
    public int getId() {
        return id;
    }

    /** Returns the ID of the user who created the playlist. */
    public int getCreatorId() {
        return creatorId;
    }

    /** Returns when the playlist was created. */
    public String getDateCreated() {
        return dateCreated;
    }

    /**
     * Returns the backing list, not a copy.
     *
     * @return the songs in this playlist
     */
    public List<Song> getSongs() {
        return songs;
    }

    /**
     * Appends a song to the end of the playlist.
     *
     * @param song the song to add
     */
    public void addSong(Song song) {
        songs.add(song);
    }
}