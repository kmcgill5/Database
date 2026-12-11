package gui;

import javafx.application.HostServices;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.SQLException;
import obj.Playlist;
import obj.Song;
import repo.PlaylistRepository;
import repo.SongRepository;
import repo.StreamRepository;

import java.util.List;

/** Browse Collection page for searching songs and streaming them. */
public class BrowsePage {

    /**
     * Builds the page for searching and browsing songs.
     *
     * @param navigator used to register refresh action when page is shown
     * @param songRepository used to search and load songs
     * @param streamRepository used to record streams
     * @param session supplies the logged-in user for the not-streamed filter
     * @param hostServices used to open a song's hyperlink in the browser
     * @return the browse page
     */
    public static VBox create(Navigator navigator, SongRepository songRepository, StreamRepository streamRepository, Session session, HostServices hostServices) {
        VBox browsePage = PageLayout.page("lightgreen");

        /* Create the header and search section labels */
        Label browseLabel = PageLayout.heading("Browse Collection", 16);
        Label searchLabel = PageLayout.heading("Search", 12);
        
        /* Create the search input field and category dropdown */
        TextField searchField = new TextField();
        searchField.setPromptText("Enter your search term");

        /* Create the search category dropdown */
        ComboBox<String> searchCategoryComboBox = new ComboBox<>();
        searchCategoryComboBox.getItems().addAll("All", "Title", "Artist", "Genre", "Release Date");
        searchCategoryComboBox.setPromptText("Select category");
        searchCategoryComboBox.setValue("Title");
        
        Label dbMessageLabel = new Label();
    
        ObservableList<Song> songsList = FXCollections.observableArrayList();

        /* Create the optional filters for award-winning songs and songs the logged-in user has not streamed */
        CheckBox awardCheckBox = new CheckBox("Award-winning songs only");
        CheckBox notStreamedCheckBox = new CheckBox("Songs I haven't streamed");

        /* Create the search button and its action handler */
        Button searchButton = new Button("Search");
        searchButton.setOnAction(event -> runSearch(songRepository, session, songsList, dbMessageLabel,
                searchField.getText(), searchCategoryComboBox.getValue(),
                awardCheckBox.isSelected(), notStreamedCheckBox.isSelected()));

        /* Create the results table and load the full song list */
        TableView<Song> table = new TableView<>();
        table.setItems(songsList);
        table.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(table, Priority.ALWAYS);
        TableColumn<Song, Void> playlistColumn = new TableColumn<>("Action");
        playlistColumn.setMinWidth(150);
        playlistColumn.setCellFactory(col -> new TableCell<>() {
            private final Button button = new Button("Lists");
            {
                button.setOnAction(event -> {
                    Integer userId = session.getUserId();
                    if (userId == null) {
                        return;
                    }
                    Stage stage = new Stage();
                    stage.setTitle("Playlists");
                    MenuButton menu = new MenuButton("Playlists");
                    try {
                        for (Playlist playlist : PlaylistRepository.getPlaylistPage(userId, 0, Integer.MAX_VALUE)) {
                            CheckBox box = new CheckBox(playlist.getName());
                            CustomMenuItem item = new CustomMenuItem(box, false);
                            menu.getItems().add(item);
                            for (int i = 0; i < playlist.getSongs().size(); i++)
                                if (playlist.getSongs().get(i).getSongId() == ((Song)getTableRow().getItem()).getSongId())
                                    box.setSelected(true);
                            box.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                                PlaylistRepository.changePlaylist(userId, playlist.getId(), ((Song)getTableRow().getItem()).getSongId(), isSelected);
                            });
                        }
                    } catch (SQLException e) {}
                    stage.setScene(new Scene(new VBox(20, menu), 10, 30));
                    stage.showAndWait();
                });
            }
            
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else setGraphic(button);
            }
        });
        TableColumn<Song, String> hyperLinkColumn = PageLayout.linkColumn("Hyperlink", hostServices, streamRepository, session);
        hyperLinkColumn.setMinWidth(200);
        table.getColumns().addAll(List.of(
                playlistColumn,
                songColumn("Song Title", "title", 150),
                songColumn("Artist", "artist", 150),
                songColumn("Genre", "genre", 100),
                songColumn("Release Date", "releaseDate", 100),
                hyperLinkColumn));
        loadAllSongs(songRepository, songsList, dbMessageLabel);

        /* Lay out the search inputs on one row and the optional filters on another */
        searchField.setPrefWidth(320);
        searchCategoryComboBox.setPrefWidth(150);
        HBox searchRow = new HBox(10, searchField, searchCategoryComboBox, searchButton);
        searchRow.setAlignment(Pos.CENTER);

        HBox filterRow = new HBox(20, awardCheckBox, notStreamedCheckBox);
        filterRow.setAlignment(Pos.CENTER);

        browsePage.getChildren().addAll(browseLabel, searchLabel, searchRow, filterRow, dbMessageLabel, table);

        navigator.onShow(Navigator.BROWSE, () -> loadAllSongs(songRepository, songsList, dbMessageLabel));

        return browsePage;
    }

    /**
     * Searches the songs and shows the matches, or an error message if the search fails.
     *
     * @param songRepository used to run the search
     * @param session supplies the logged-in user for the not-streamed filter
     * @param songsList the list backing the table
     * @param dbMessageLabel shows any error message
     * @param term the text to search for
     * @param category the field to search
     * @param awardOnly true to keep only award-winning songs
     * @param notStreamedOnly true to keep only songs the logged-in user has not streamed
     */
    private static void runSearch(SongRepository songRepository, Session session, ObservableList<Song> songsList,
                                  Label dbMessageLabel, String term, String category,
                                  boolean awardOnly, boolean notStreamedOnly) {
        Integer userId = session.getUserId();
        if (notStreamedOnly && userId == null) {
            dbMessageLabel.setText("Log in to filter songs you haven't streamed.");
            return;
        }
        try {
            songsList.setAll(songRepository.searchMemberCatalog(term, category, awardOnly,
                    notStreamedOnly ? userId : null));
            dbMessageLabel.setText("");
        } catch (Exception e) { /* Handle any exceptions that occur during the search */
            dbMessageLabel.setText("Search failed: " + e.getMessage());
        }
    }

    /**
     * Fills the table with every song, or shows an error message if loading fails.
     *
     * @param songRepository used to load the songs
     * @param songsList the list backing the table
     * @param dbMessageLabel shows any error message
     */
    private static void loadAllSongs(SongRepository songRepository, ObservableList<Song> songsList,
                                     Label dbMessageLabel) {
        try {
            songsList.setAll(songRepository.getAllSongs());
        } catch (Exception e) {
            dbMessageLabel.setText("Couldn't load songs: " + e.getMessage());
        }
    }

    /**
     * Creates a table column that shows one property of a song.
     *
     * @param header the column heading
     * @param property the {@link Song} property name to display
     * @param minWidth the minimum column width
     * @return the configured column
     */
    private static TableColumn<Song, String> songColumn(String header, String property, double minWidth) {
        //Please don't get rid of <> in a commit my maven build, it ensures type safety for the TableView columns
        TableColumn<Song, String> column = new TableColumn<>(header);
        column.setMinWidth(minWidth);
        column.setCellValueFactory(new PropertyValueFactory<Song, String>(property));
        return column;
    }
}
