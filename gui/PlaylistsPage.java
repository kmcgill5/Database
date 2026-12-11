package gui;

import javafx.application.HostServices;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import obj.Playlist;
import obj.Song;
import repo.PlaylistRepository;
import repo.StreamRepository;
import gui.Session;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Playlists page showing the signed-in member's playlists, one page at a time. */
public class PlaylistsPage {

    /**
     * Builds one table per playlist, listing its songs.
     *
     * @param playlistRepository loads the playlists and their songs
     * @param navigator used to reload the page on each visit
     * @param session supplies the logged-in user whose playlists are shown
     * @param hostServices used to open a song's hyperlink in the browser
     * @return the playlists page
     */
    public static VBox create(PlaylistRepository playlistRepository, StreamRepository streamRepository, Navigator navigator, Session session,
                              HostServices hostServices) {
        /* Create the layout and title label for the playlists page */
        VBox playlistsPage = PageLayout.page("lightblue");
        Label playlistsLabel = PageLayout.heading("My Playlists", 16);
        playlistsPage.getChildren().add(playlistsLabel);

        /*  Pagination setup */
        int pageSize = 5;
        int[] page = {0};

        /* Create the container for the playlist entries */
        VBox entries = new VBox(10);
        entries.setAlignment(Pos.CENTER);
        Label countLabel = new Label();
        Button previousButton = new Button("Previous");
        Button nextButton = new Button("Next");
        HBox pager = new HBox(10, previousButton, countLabel, nextButton);
        pager.setAlignment(Pos.CENTER);
        /* Button to create a named playlist, with an error line for invalid names or failures */
        Button newPlaylistButton = new Button("New Playlist");
        Button deletePlaylistButton = new Button("Delete Playlist");
        Label createError = new Label();
        createError.setStyle("-fx-text-fill: red;");
        playlistsPage.getChildren().addAll(newPlaylistButton, deletePlaylistButton, createError, entries, pager);

        Runnable showPage = () -> { /* Show the current page of the logged-in user's playlists */
            Integer userId = session.getUserId();
            if (userId == null) {
                entries.getChildren().setAll(new Label("Log in to see your playlists."));
                countLabel.setText("");
                previousButton.setDisable(true);
                nextButton.setDisable(true);
                return;
            }
            try {
                /* Get the playlist count for this user and calculate the page count */
                int total = playlistRepository.getPlaylistCount(userId);
                int pageCount = Math.max(1, (total + pageSize - 1) / pageSize);
                page[0] = Math.min(page[0], pageCount - 1);
                List<Playlist> playlists = PlaylistRepository.getPlaylistPage(userId, page[0] * pageSize, pageSize);
                
                List<Node> rows = new ArrayList<>();
                for (Playlist playlist : playlists) { // The query already returns only this user's playlists
                    rows.add(playlistHeading(playlist));
                    
                    rows.add(songTable(playlist.getSongs(), hostServices, streamRepository, session));
                }
                entries.getChildren().setAll(rows);
                countLabel.setText("Page " + (page[0] + 1) + " of " + pageCount + " (" + total + " playlists)");
                previousButton.setDisable(page[0] == 0);
                nextButton.setDisable(page[0] >= pageCount - 1);
            } catch (SQLException e) { 
                entries.getChildren().setAll(new Label("Couldn't load playlists: " + e.getMessage()));
                countLabel.setText("");
                previousButton.setDisable(true);
                nextButton.setDisable(true);
            }
        };
        /* Set up the navigation buttons */
        previousButton.setOnAction(event -> {
            page[0]--;
            showPage.run();
        });
        /* Set up the next button */
        nextButton.setOnAction(event -> {
            page[0]++;
            showPage.run();
        });
        /* Create a playlist with the name the user enters, then show the page where it is listed */
        newPlaylistButton.setOnAction(event -> {
            Integer userId = session.getUserId();
            if (userId == null) {
                createError.setText("Log in to create a playlist.");
                return;
            }
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("New Playlist");
            dialog.setHeaderText(null);
            dialog.setContentText("Playlist name:");
            dialog.showAndWait().ifPresent(input -> {
                String name = input.trim();
                if (name.isEmpty()) {
                    createError.setText("Playlist name can't be blank.");
                    return;
                }
                /* Matches the playlist.name column, varchar(45) in Dump.sql */
                if (name.length() > 45) {
                    createError.setText("Playlist name must be 45 characters or fewer.");
                    return;
                }
                try {
                    playlistRepository.createPlaylist(userId, name);
                    createError.setText("");
                    page[0] = Integer.MAX_VALUE; // showPage clamps this to the last page
                    showPage.run();
                } catch (SQLException e) {
                    createError.setText("Couldn't create playlist: " + e.getMessage());
                }
            });
        });
        deletePlaylistButton.setOnAction(event -> {
           Stage stage = new Stage();
           stage.setTitle("Delete Playlist");
           VBox vbox = new VBox(20);
           ToggleGroup group = new ToggleGroup();
           List<Integer> playlist_ids = new ArrayList<>();
           try {
               for (Playlist playlist : PlaylistRepository.getPlaylistPage(session.getUserId(), 0, Integer.MAX_VALUE)) {
                   RadioButton radio = new RadioButton(playlist.getName());
                   radio.setToggleGroup(group);
                   vbox.getChildren().add(radio);
                   playlist_ids.add(playlist.getId());
               }
           } catch (SQLException e) {}
           stage.setOnCloseRequest(e -> {
               if (group.getToggles().indexOf(group.getSelectedToggle()) > -1)
                   PlaylistRepository.deletePlaylist(playlist_ids.get(group.getToggles().indexOf(group.getSelectedToggle())));
           });
           stage.setScene(new Scene(vbox, 20, 150));
           stage.showAndWait();
        });
        /* Show the initial page */
        showPage.run();
        /* Reload from the first page each time the page is opened, so it reflects the current login */
        navigator.onShow(Navigator.PLAYLISTS, () -> {
            page[0] = 0;
            showPage.run();
        });

        return playlistsPage;
    }

    /**
     * Builds the heading label for a playlist.
     *
     * @param playlist the playlist to describe
     * @return the heading label
     */
    private static Label playlistHeading(Playlist playlist) {
        return new Label(playlist.getName() + " (ID: " + playlist.getId()
                + ", Date Created: " + playlist.getDateCreated() + ")");
    }

    /**
     * Builds a table listing the songs in a playlist.
     *
     * @param songs the songs to show
     * @param hostServices used to open a song's hyperlink in the browser
     * @return the song table
     */
    private static TableView<Song> songTable(List<Song> songs, HostServices hostServices, StreamRepository streamRepository, Session session) {
        TableView<Song> songTable = new TableView<>();
        songTable.getColumns().addAll(List.of(
                songColumn("Title", "title"),
                songColumn("Artist", "artist"),
                songColumn("Genre", "genre"),
                songColumn("Release Date", "releaseDate"),
                PageLayout.linkColumn("HyperLink", hostServices, streamRepository, session)));
        songTable.setItems(FXCollections.observableArrayList(songs));
        return songTable;
    }

    /**
     * Creates a table column that shows one property of a song.
     *
     * @param header the column heading
     * @param property the {@link Song} property name to display
     * @return the configured column
     */
    private static TableColumn<Song, String> songColumn(String header, String property) {
        TableColumn<Song, String> column = new TableColumn<>(header);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }
}
