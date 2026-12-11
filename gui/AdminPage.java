package gui;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import jdbc.SqlScripts;
import obj.RankRow;
import obj.Song;
import repo.StreamRepository;
import repo.SongRepository;
import repo.UserRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.List;
import java.util.concurrent.Callable;

/** Builds the admin page: report tabs plus song, album, and member management. */
public class AdminPage {
    /* Builds the tabs for the admin page */
    private static List<Tab> buildTabs(StreamRepository streamRepository, SongRepository songRepository, UserRepository userRepository, Navigator navigator) {
        return List.of(
                new Tab("Top Songs (Last Month)", topSongsTab(streamRepository)),
                new Tab("Top Artists", topArtistsTab(streamRepository)),
                new Tab("Members Who Streamed a Song", membersWhoStreamedSongTab(streamRepository)),
                new Tab("Hourly Streams for a Song", hourlyStreamsTab(streamRepository)),
                new Tab("Add/Remove Songs", addRemoveSongTab(songRepository)),
                new Tab("Add/Remove Albums", addRemoveAlbumTab(songRepository)),
                new Tab("Add/Remove Members", addRemoveMemberTab(userRepository, navigator)),
                new Tab("Edit Songs/Albums/Artists", editTab(songRepository))


        );
    }
    /* Creates the admin page layout with tabs */
    public static VBox createAdminPage(StreamRepository streamRepository, SongRepository songRepository, UserRepository userRepository, Navigator navigator) {
        /* Create the admin page layout */
        VBox adminPage = PageLayout.page("lightpink");
        /* Create the admin panel heading */
        Label adminLabel = PageLayout.heading("Admin Panel", 16);

        adminPage.getChildren().addAll(adminLabel, buildTabPane(streamRepository, songRepository, userRepository, navigator));
        return adminPage;
    }

    /**
     * Builds the tab pane that holds the report tabs.
     *
     * @param streamRepository used by the report tabs to load their data
     * @param songRepository used by the add/remove tabs to perform their respective actions
     * @return the tab pane
     */
    private static TabPane buildTabPane(StreamRepository streamRepository, SongRepository songRepository, UserRepository userRepository, Navigator navigator) {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        /* Tab data loads here, once at startup; restart the app to see new rows */
        tabs.getTabs().addAll(buildTabs(streamRepository, songRepository, userRepository, navigator));
        return tabs;
    }
    /* Wraps a tab's sections in a scrollable column */
    private static ScrollPane tabContent(Node... sections) {
        VBox column = new VBox(15, sections);
        column.setPadding(new Insets(15));
        ScrollPane scroll = new ScrollPane(column);
        scroll.setFitToWidth(true);
        return scroll;
    }

    /* Creates a white card with a heading and its controls */
    static VBox section(String title, Node... controls) {
        VBox card = new VBox(10);
        card.getChildren().add(PageLayout.heading(title, 12));
        card.getChildren().addAll(controls);
        card.setPadding(new Insets(15));
        card.setMaxWidth(520);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 6;"
                + " -fx-border-color: #d0d0d0; -fx-border-radius: 6;");
        return card;
    }

    /* Lays out one label per field, aligned in two columns */
    static GridPane form(String[] labels, Region... fields) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        for (int i = 0; i < labels.length; i++) {
            fields[i].setPrefWidth(320);
            grid.add(new Label(labels[i]), 0, i);
            grid.add(fields[i], 1, i);
        }
        return grid;
    }

    /* Creates the "Top Songs" tab for the admin page */
    private static VBox topSongsTab(StreamRepository streamRepository) {
        return reportTab(
                "Top 10 songs by streams in the last month",
                streamRepository::getTopSongsLastMonth,
                col("#", "rank", 40),
                col("Song Title", "title", 220),
                col("Artist", "artist", 200),
                col("Streams", "streams", 90));
    }
    /* Creates the "Top Artists" tab for the admin page */
    private static VBox topArtistsTab(StreamRepository streamRepository) {
        return reportTab(
                "Artists ranked by total streams",
                streamRepository::getTopArtists,
                col("#", "rank", 40),
                col("Artist", "artist", 250),
                col("Streams", "streams", 90));
    }

    /* Creates the "Members Who Streamed a Song" tab, with a song title filter */
    private static VBox membersWhoStreamedSongTab(StreamRepository streamRepository) {
        TableView<RankRow> table = new TableView<>();
        table.getColumns().add(col("Song Title", "title", 220));
        table.getColumns().add(col("Member Name", "artist", 200));
        table.getColumns().add(col("Streams", "streams", 90));

        TextField titleField = new TextField();
        titleField.setPromptText("Filter by song title (leave blank for all songs)");
        Button searchButton = new Button("Search");

        Runnable load = () -> fillTable(table,
                () -> streamRepository.getMembersWhoStreamedSong(titleField.getText()));
        searchButton.setOnAction(event -> load.run());
        titleField.setOnAction(event -> load.run());
        load.run();

        HBox searchBar = new HBox(10, titleField, searchButton);
        VBox box = new VBox(10, new Label("Members who streamed a particular song"), searchBar, table);
        box.setPadding(new Insets(10));
        return box;
    }
    /* Creates the hourly streaming trend tab for the admin page */
    private static VBox hourlyStreamsTab(StreamRepository streamRepository) {
        return reportTab(
                "Hourly streaming trend (last 24 hours)",
                streamRepository::getHourlyStreamingTrend,
                col("Hour", "hour", 100),
                col("Song Title", "title", 220),
                col("Streams", "streams", 90));
    }
    /* Creates the add/remove song tab for the admin page */
    private static ScrollPane addRemoveSongTab(SongRepository songRepository) {
        return tabContent(
            new Label("Add or remove songs from the database"),
            removeSongBox(songRepository),
            addSongBox(songRepository));
    }

    /* Creates the add/remove album tab for the admin page */
    private static ScrollPane addRemoveAlbumTab(SongRepository songRepository) {
        return tabContent(
            new Label("Add or remove albums from the database"),
            removeAlbumBox(songRepository),
            addAlbumBox(songRepository));
    }
    /* Creates the add/remove member tab for the admin page */
    private static ScrollPane addRemoveMemberTab(UserRepository userRepository, Navigator navigator) {
        TextField userIdField = new TextField();
        userIdField.setPromptText("User ID");

        Button removeButton = new Button("Remove Member");

        Label messageLabel = new Label();
        removeButton.setOnAction(event -> {
            try {
                int userId = Integer.parseInt(userIdField.getText());
                userRepository.adminRemoveUser(userId);
                messageLabel.setText("Member removed successfully");
            } catch (NumberFormatException e) {
                messageLabel.setText("Invalid user ID");
            } catch (SQLException e) {
                messageLabel.setText("Failed to remove member: " + e.getMessage());
            }
        });

        VBox addMemberBox = CreateUserPage.create(userRepository, navigator, true);

        return tabContent(
            new Label("Add or remove members from the database"),
            section("Remove Member", userIdField, removeButton, messageLabel),
            addMemberBox);
    }

    /* Creates a table column for the report tabs */
    public static <T> TableColumn<T, Object> col(String header, String property, double width) {
        TableColumn<T, Object> column = new TableColumn<>(header);
        column.setMinWidth(width);
        column.setCellValueFactory(new PropertyValueFactory<T, Object>(property));
        return column;
    }

    private static ScrollPane editTab(SongRepository songRepository) {
        return tabContent(
                new Label("Modify song, album, and artist information. Fill in every field except where marked optional."),
                editSongBox(songRepository),
                editAlbumBox(songRepository),
                editArtistBox(songRepository));
    }


    private static VBox editSongBox(SongRepository songRepository) {
        TextField idField = new TextField();
        TextField titleField = new TextField();
        TextField releaseField = new TextField();
        releaseField.setPromptText("YYYY-MM-DD");
        TextField genreField = new TextField();
        TextField durationField = new TextField();
        durationField.setPromptText("HH:MM:SS");
        TextField urlField = new TextField();
        TextField albumIdField = new TextField();
        Button saveButton = new Button("Save Song");
        Label messageLabel = new Label();

        saveButton.setOnAction(event -> {
            try (Connection con = songRepository.openConnection()) {
                Song song = new Song(Integer.parseInt(idField.getText().trim()), titleField.getText().trim(), null,
                        genreField.getText().trim(), releaseField.getText().trim(), urlField.getText().trim());
                song.setAlbumId(Integer.parseInt(albumIdField.getText().trim()));
                song.setDuration(durationField.getText().trim());
                editSong(con, song);
                messageLabel.setText("Song " + song.getSongId() + " updated.");
            } catch (IllegalArgumentException e) { // also covers NumberFormatException
                messageLabel.setText("Check the IDs (numbers), date (YYYY-MM-DD) and duration (HH:MM:SS).");
            } catch (SQLException e) {
                messageLabel.setText("Not updated: " + e.getMessage());
            }
        });

        GridPane fields = form(
                new String[] {"Song ID", "Title", "Release date", "Genre", "Duration", "URL", "Album ID"},
                idField, titleField, releaseField, genreField, durationField, urlField, albumIdField);
        return section("Edit Song", fields, saveButton, messageLabel);
    }

    private static VBox editAlbumBox(SongRepository songRepository) {
        TextField idField = new TextField();
        TextField titleField = new TextField();
        TextField releaseField = new TextField();
        releaseField.setPromptText("YYYY-MM-DD");
        TextField genreField = new TextField();
        TextField labelField = new TextField();
        Button saveButton = new Button("Save Album");
        Label messageLabel = new Label();

        saveButton.setOnAction(event -> {
            try (Connection con = songRepository.openConnection()) {
                int albumId = Integer.parseInt(idField.getText().trim());
                editAlbum(con, albumId, titleField.getText().trim(), releaseField.getText().trim(),
                        genreField.getText().trim(), labelField.getText().trim());
                messageLabel.setText("Album " + albumId + " updated.");
            } catch (IllegalArgumentException e) {
                messageLabel.setText("Check the album ID (a number) and date (YYYY-MM-DD).");
            } catch (SQLException e) {
                messageLabel.setText("Not updated: " + e.getMessage());
            }
        });

        GridPane fields = form(
                new String[] {"Album ID", "Title", "Release date", "Genre", "Label"},
                idField, titleField, releaseField, genreField, labelField);
        return section("Edit Album", fields, saveButton, messageLabel);
    }

    private static VBox editArtistBox(SongRepository songRepository) {
        TextField idField = new TextField();
        TextField nameField = new TextField();
        nameField.setPromptText("Optional: leave blank to keep the current name");
        TextField stateField = new TextField();
        TextField countryField = new TextField();
        Button saveButton = new Button("Save Artist");
        Label messageLabel = new Label();

        saveButton.setOnAction(event -> {
            try (Connection con = songRepository.openConnection()) {
                int artistId = Integer.parseInt(idField.getText().trim());
                String state = stateField.getText().trim();
                editArtist(con, artistId, state.isEmpty() ? null : state, countryField.getText().trim());
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    /* An artist is either a solo artist or a group, so rename whichever one this ID is */
                    try {
                        renameSoloArtist(con, artistId, name);
                    } catch (SQLException e) {
                        if (!e.getMessage().startsWith("No solo artist")) {
                            throw e; // e.g. a group still lists this solo artist by its old name
                        }
                        renameGroup(con, artistId, name);
                    }
                }
                messageLabel.setText("Artist " + artistId + " updated.");
            } catch (NumberFormatException e) {
                messageLabel.setText("Artist ID must be a number.");
            } catch (SQLException e) {
                messageLabel.setText("Not updated: " + e.getMessage());
            }
        });

        GridPane fields = form(
                new String[] {"Artist ID", "Name", "State/province", "Country"},
                idField, nameField, stateField, countryField);
        return section("Edit Artist", fields, saveButton, messageLabel);
    }





    /**
     * Edits an existing song in the database.
     *
     * @param con an open connection; the caller controls commit and rollback
     * @param song the song to save, with {@code songId} set to the row to update
     * @throws SQLException if the song ID or album ID is missing, no row matches, or the update fails
     */
    public static void editSong(Connection con, Song song) throws SQLException {
        if (song.getSongId() == null) {
            throw new SQLException("Song ID is required to edit a song");
        }
        try (PreparedStatement statement = con.prepareStatement(SqlScripts.load("admin_song_update.sql"))) {
            bindSong(statement, song);
            statement.setInt(7, song.getSongId());
            if (statement.executeUpdate() == 0) {
                throw new SQLException("No song found with ID " + song.getSongId());
            }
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
        if (song.getAlbumId() == null) {
            throw new SQLException("Album ID is required for a song");
        }
        statement.setString(1, song.getTitle());
        statement.setDate(2, Date.valueOf(song.getReleaseDate()));
        statement.setString(3, song.getGenre());
        statement.setTime(4, Time.valueOf(song.getDuration()));
        statement.setString(5, song.getHyperLink());
        statement.setInt(6, song.getAlbumId());
    }


    /**
     * Edits an existing album.
     *
     * @param con an open connection; the caller controls commit and rollback
     * @param albumId the album to update
     * @param title the new title
     * @param release the new release date in {@code yyyy-mm-dd} format
     * @param genre the new genre, or {@code null}
     * @param label the new record label
     * @throws SQLException if no album matches or the update fails
     */
    public static void editAlbum(Connection con, int albumId, String title, String release,
                                 String genre, String label) throws SQLException {
        try (PreparedStatement statement = con.prepareStatement(SqlScripts.load("admin_album_update.sql"))) {
            statement.setString(1, title);
            statement.setDate(2, Date.valueOf(release));
            statement.setString(3, genre);
            statement.setString(4, label);
            statement.setInt(5, albumId);
            requireUpdated(statement.executeUpdate(), "album", albumId);
        }
    }

    /**
     * Edits an artist's state and country.
     *
     * @param con an open connection; the caller controls commit and rollback
     * @param artistId the artist to update
     * @param state the new state, or {@code null}
     * @param country the new country
     * @throws SQLException if no artist matches or the update fails
     */
    public static void editArtist(Connection con, int artistId, String state, String country) throws SQLException {
        try (PreparedStatement statement = con.prepareStatement(SqlScripts.load("admin_artist_update.sql"))) {
            statement.setString(1, state);
            statement.setString(2, country);
            statement.setInt(3, artistId);
            requireUpdated(statement.executeUpdate(), "artist", artistId);
        }
    }

    /**
     * Renames a solo artist. Fails if a group still references the old name.
     *
     * @param con an open connection; the caller controls commit and rollback
     * @param artistId the solo artist to rename
     * @param name the new name
     * @throws SQLException if no solo artist matches or the update fails
     */
    public static void renameSoloArtist(Connection con, int artistId, String name) throws SQLException {
        try (PreparedStatement statement = con.prepareStatement(SqlScripts.load("admin_solo_artist_rename.sql"))) {
            statement.setString(1, name);
            statement.setInt(2, artistId);
            requireUpdated(statement.executeUpdate(), "solo artist", artistId);
        }
    }

    /**
     * Renames a group. Fails if a group member link still references the old name.
     *
     * @param con an open connection; the caller controls commit and rollback
     * @param artistId the group to rename
     * @param name the new name
     * @throws SQLException if no group matches or the update fails
     */
    public static void renameGroup(Connection con, int artistId, String name) throws SQLException {
        try (PreparedStatement statement = con.prepareStatement(SqlScripts.load("admin_group_rename.sql"))) {
            statement.setString(1, name);
            statement.setInt(2, artistId);
            requireUpdated(statement.executeUpdate(), "group", artistId);
        }
    }

    /* Throws if an update matched no row */
    private static void requireUpdated(int rowsUpdated, String what, int id) throws SQLException {
        if (rowsUpdated == 0) {
            throw new SQLException("No " + what + " found with ID " + id);
        }
    }

    
    // builds a "table tab" is empty then gets passed the query from StreamRepository
    @SafeVarargs
    public static VBox reportTab(String description,
                                 Callable<List<RankRow>> query,
                                 TableColumn<RankRow, ?>... columns) {
        TableView<RankRow> table = new TableView<>();
        table.getColumns().addAll(columns);
        fillTable(table, query);

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(event -> fillTable(table, query));

        VBox box = new VBox(10, new HBox(10, new Label(description), refreshButton), table);
        box.setPadding(new Insets(4));
        return box;
    }

    /**
     * Fills a table with the rows returned by a query. If the query fails, shows an error placeholder instead.
     *
     * @param table the table to fill
     * @param query the query that supplies the rows
     */
    private static void fillTable(TableView<RankRow> table, Callable<List<RankRow>> query) {
        try { /* Attempt to fetch and display the data */
            table.setItems(FXCollections.observableArrayList(query.call()));
        } catch (Exception e) { /* Handle any exceptions that occur while fetching the data */
            table.setPlaceholder(new Label("Could not load: " + e.getMessage()));
        }
    }

    /* Builds the form that removes a song by ID */
    public static VBox removeSongBox(SongRepository songRepository) {
        TextField songIdRemoveField = new TextField();
        songIdRemoveField.setPromptText("Enter the song ID to remove");

        Button removeSongButton = new Button("Remove Song");

        Label messageLabel = new Label();

        removeSongButton.setOnAction(event -> {
            String songIdText = songIdRemoveField.getText().trim();
            if (songIdText.isEmpty()) {
                messageLabel.setText("Please enter a song ID.");
            } else {
                try {
                    int songId = Integer.parseInt(songIdText);
                    String message = songRepository.removeSong(songId);
                    messageLabel.setText(message);
                } catch (NumberFormatException e) {
                    messageLabel.setText("Invalid song ID.");
                } catch (SQLException e) {
                    messageLabel.setText("Error removing song: " + e.getMessage());
                }
            }
        });
        return section("Remove Song", songIdRemoveField, removeSongButton, messageLabel);
    }

    /* Builds the form that adds a song and links it to its artist and writer */
    public static VBox addSongBox(SongRepository songRepository) {
        TextField titleField = new TextField();
        titleField.setPromptText("Song title");
        TextField artistField = new TextField();
        artistField.setPromptText("Solo artist or group name (must already exist)");
        TextField albumIdField = new TextField();
        albumIdField.setPromptText("Album ID");
        TextField writerIdField = new TextField();
        writerIdField.setPromptText("Writer ID");
        DatePicker releaseDatePicker = new DatePicker();
        releaseDatePicker.setPromptText("Pick a release date");
        releaseDatePicker.setMaxWidth(Double.MAX_VALUE);
        TextField genreField = new TextField();
        genreField.setPromptText("e.g. Pop");
        TextField durationField = new TextField();
        durationField.setPromptText("HH:MM:SS, e.g. 00:03:30");
        TextField urlField = new TextField();
        urlField.setPromptText("https://...");

        Label previewLabel = new Label();
        previewLabel.setWrapText(true);
        previewLabel.setStyle("-fx-background-color: #f4f4f4; -fx-padding: 8; -fx-background-radius: 4;");

        Button addSongButton = new Button("Add Song");
        Label addResultLabel = new Label();
        addResultLabel.setWrapText(true);

        Button verifyButton = new Button("Check in Browse Songs");
        verifyButton.setDisable(true);
        Label verifyResultLabel = new Label();
        verifyResultLabel.setWrapText(true);

        Integer[] addedSongId = {null};

        Runnable refresh = () -> {
            String problem = addSongProblem(titleField.getText(), artistField.getText(), albumIdField.getText(),
                    writerIdField.getText(), releaseDatePicker.getValue(), genreField.getText(), durationField.getText(),
                    urlField.getText());
            previewLabel.setText(problem == null
                    ? "Ready to add: \"" + titleField.getText().trim() + "\" by " + artistField.getText().trim()
                            + " (album " + albumIdField.getText().trim() + ", writer " + writerIdField.getText().trim() + "), "
                            + releaseDatePicker.getValue() + ", " + genreField.getText().trim() + ", "
                            + durationField.getText().trim()
                    : "Still needed: " + problem);
            addSongButton.setDisable(problem != null);
        };
        titleField.textProperty().addListener(observable -> refresh.run());
        genreField.textProperty().addListener(observable -> refresh.run());
        durationField.textProperty().addListener(observable -> refresh.run());
        urlField.textProperty().addListener(observable -> refresh.run());
        artistField.textProperty().addListener(observable -> refresh.run());
        albumIdField.textProperty().addListener(observable -> refresh.run());
        writerIdField.textProperty().addListener(observable -> refresh.run());
        releaseDatePicker.valueProperty().addListener(observable -> refresh.run());
        refresh.run();

        addSongButton.setOnAction(event -> {
            try {
                Song song = new Song(
                        0,
                        titleField.getText().trim(),
                        artistField.getText().trim(),
                        genreField.getText().trim(),
                        releaseDatePicker.getValue().toString(),
                        urlField.getText().trim());
                song.setAlbumId(Integer.parseInt(albumIdField.getText().trim()));
                song.setDuration(durationField.getText().trim());
                songRepository.addSong(song, Integer.parseInt(writerIdField.getText().trim()));
                addedSongId[0] = song.getSongId();
                addResultLabel.setText("Added song #" + song.getSongId() + ". Check it in Browse Songs to confirm.");
                verifyResultLabel.setText("");
                verifyButton.setDisable(false);
                titleField.clear();
                urlField.clear();
            } catch (SQLException e) {
                addResultLabel.setText("Not added: " + e.getMessage());
            }
        });

        verifyButton.setOnAction(event -> {
            try {
                Song found = songRepository.getAllSongs().stream()
                        .filter(song -> addedSongId[0] != null && addedSongId[0].equals(song.getSongId()))
                        .findFirst()
                        .orElse(null);
                verifyResultLabel.setText(found == null
                        ? "NOT visible in Browse Songs. The song has no artist link, so check the artist was saved."
                        : "Visible in Browse Songs as \"" + found.getTitle() + "\" by " + found.getArtist()
                                + ", genre " + found.getGenre() + ", released " + found.getReleaseDate() + ".");
            } catch (SQLException e) {
                verifyResultLabel.setText("Could not check Browse Songs: " + e.getMessage());
            }
        });

        GridPane fields = form(
                new String[] {"Title", "Artist", "Album ID", "Writer ID", "Release date", "Genre", "Duration", "URL"},
                titleField, artistField, albumIdField, writerIdField, releaseDatePicker, genreField, durationField, urlField);

        return section("Add Song", fields, previewLabel, addSongButton, addResultLabel, verifyButton, verifyResultLabel);
    }

    /**
     * Returns the first missing or invalid song field, or {@code null} when the song can be added.
     */
    private static String addSongProblem(String title, String artist, String albumId, String writerId,
                                         Object releaseDate, String genre, String duration, String url) {
        if (title == null || title.isBlank()) {
            return "a title";
        }
        if (artist == null || artist.isBlank()) {
            return "an artist name";
        }
        if (albumId == null || !albumId.trim().matches("\\d+")) {
            return "an Album ID (a number)";
        }
        if (writerId == null || !writerId.trim().matches("\\d+")) {
            return "a Writer ID (a number)";
        }
        if (releaseDate == null) {
            return "a release date";
        }
        if (genre == null || genre.isBlank()) {
            return "a genre";
        }
        if (duration == null || !duration.trim().matches("\\d{1,2}:\\d{2}:\\d{2}")) {
            return "a duration in HH:MM:SS";
        }
        if (url == null || url.isBlank()) {
            return "a URL";
        }
        return null;
    }

    /* Builds the form that removes an album by ID */
    public static VBox removeAlbumBox(SongRepository songRepository) {
        TextField albumIdField = new TextField();
        albumIdField.setPromptText("Album ID");

        Button removeAlbumButton = new Button("Remove Album");
        Label messageLabel = new Label();

        removeAlbumButton.setOnAction(event -> {
            String albumIdText = albumIdField.getText().trim();
            if (albumIdText.isEmpty()) {
                messageLabel.setText("Please enter the album ID.");
            } else {
                try {
                    int albumId = Integer.parseInt(albumIdText);
                    String result = songRepository.removeAlbum(albumId);
                    messageLabel.setText(result);
                } catch (NumberFormatException e) {
                    messageLabel.setText("Invalid album ID.");
                } catch (SQLException e) {
                    messageLabel.setText("Error removing album: " + e.getMessage());
                }
            }
        });

        return section("Remove Album", albumIdField, removeAlbumButton, messageLabel);
    }

    /* Builds the form that adds an album */
    public static VBox addAlbumBox(SongRepository songRepository) {
        TextField titleField = new TextField();
        titleField.setPromptText("Title");
        TextField releaseField = new TextField();
        releaseField.setPromptText("Release Date (YYYY-MM-DD)");
        TextField genreField = new TextField();
        genreField.setPromptText("Genre");
        TextField labelField = new TextField();
        labelField.setPromptText("Label");
        GridPane fields = form(
            new String[] {"Title", "Release date", "Genre", "Label"},
            titleField, releaseField, genreField, labelField);

        Button addAlbumButton = new Button("Add Album");
        Label messageLabel = new Label();

        addAlbumButton.setOnAction(event -> {
            String titleText = titleField.getText().trim();
            String releaseText = releaseField.getText().trim();
            String genreText = genreField.getText().trim();
            String labelText = labelField.getText().trim();

            if (titleText.isEmpty() || releaseText.isEmpty() || genreText.isEmpty() || labelText.isEmpty()) {
                messageLabel.setText("Please fill in all fields.");
            } else {
                try {
                    songRepository.addAlbum(titleText, releaseText, genreText, labelText);
                    messageLabel.setText("Album added successfully.");
                } catch (NumberFormatException e) {
                    messageLabel.setText("Invalid album ID.");
                } catch (SQLException e) {
                    messageLabel.setText("Error adding album: " + e.getMessage());
                }
            }
        });

        return section("Add Album", fields, addAlbumButton, messageLabel);
    }
}


