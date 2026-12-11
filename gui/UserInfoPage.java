package gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import obj.RankRow;
import repo.StreamRepository;
import repo.UserRepository;

import java.sql.SQLException;


/** User info page with the streaming history and profile tabs. */
public class UserInfoPage {

    /**
     * Builds the streaming history tab.
     *
     * @param navigator        used to reload the history on each visit
     * @param streamRepository source of the streaming history rows
     * @param session          supplies the logged-in user's id
     * @return the user info page
     */
    public static VBox create(Navigator navigator, StreamRepository streamRepository,
                              UserRepository userRepository, Session session) {
        VBox userInfoPage = PageLayout.page("lightcoral");
        Label userInfoLabel = PageLayout.heading("User Information", 16);

        TableView<RankRow> historyTable = buildHistoryTable();
        TableView<RankRow> topArtistsTable = buildTopArtistsTable();



        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        // The table belongs only inside the tab; adding it to the page too would move it out.

        ProfileTab profileTab = new ProfileTab(userRepository, session);
        tabs.getTabs().add(new Tab("Profile", profileTab.getRoot()));
        tabs.getTabs().add(new Tab("History", tabContent("Your streams, newest first", historyTable)));
        tabs.getTabs().add(new Tab("Top Artists", tabContent("The artists you listen to most", topArtistsTable)));

        // Reloads on every visit so newly played streams and the current profile appear.
        // Navigator keeps one action per page, so both reloads share this one.
        navigator.onShow(Navigator.USER_INFO, () -> {
            loadHistory(historyTable, streamRepository, session);
            loadTopArtists(topArtistsTable, streamRepository, session);
            profileTab.load();
        });

        userInfoPage.getChildren().addAll(userInfoLabel, tabs);

        return userInfoPage;
    }

    /**
     * Builds the history table with Position, Date, Time Stamp, Song Title and Artist columns.
     *
     * @return an empty table, filled later by {@link #loadHistory}
     */
    private static TableView<RankRow> buildHistoryTable() {
        TableView<RankRow> table = new TableView<>();
        // getHour() is DATE_FORMAT output 'yyyy-MM-dd HH:mm:ss': 0-10 is the date, 11+ is the time.
        TableColumn<RankRow, String> dateCol = new TableColumn<>("Date");
        dateCol.setMinWidth(100);
        dateCol.setCellValueFactory(c ->
                new SimpleStringProperty(slice(c.getValue().getHour(), 0, 10)));

        TableColumn<RankRow, String> timeCol = new TableColumn<>("Time Stamp");
        timeCol.setMinWidth(80);
        timeCol.setCellValueFactory(c ->
                new SimpleStringProperty(slice(c.getValue().getHour(), 11, Integer.MAX_VALUE)));

        // getStreams() actually holds position_sec from the query: seconds into the song, -1 if finished.
        TableColumn<RankRow, String> positionCol = new TableColumn<>("Position");
        positionCol.setMinWidth(90);
        positionCol.setCellValueFactory(c -> {
            long sec = c.getValue().getStreams();
            return new SimpleStringProperty(sec < 0 ? "Finished"
                    : String.format("%d:%02d", sec / 60, sec % 60));
        });
        table.getColumns().add(positionCol);

        table.getColumns().add(dateCol);
        table.getColumns().add(timeCol);
        table.getColumns().add(AdminPage.col("Song Title", "title", 220));
        table.getColumns().add(AdminPage.col("Artist", "artist", 200));
        return table;
    }

    private static TableView<RankRow> buildTopArtistsTable() {
        TableView<RankRow> table = new TableView<>();
        table.getColumns().add(AdminPage.col("Rank", "rank", 60));
        table.getColumns().add(AdminPage.col("Artist", "artist", 250));
        table.getColumns().add(AdminPage.col("Streams", "streams", 90));
        return table;
    }

    private static void loadTopArtists(TableView<RankRow> table, StreamRepository streamRepository, Session session) {
        Integer userId = session.getUserId();
        if (userId == null) {
            table.getItems().clear();
            return;
        }
        try {
            table.setItems(FXCollections.observableArrayList(streamRepository.getMemberTopArtists(userId)));
        } catch (SQLException e) {
            table.getItems().clear();
            table.setPlaceholder(new Label("Could not load top artists: " + e.getMessage()));
        }
    }


    /**
     * Returns the part of {@code text} from {@code begin} to {@code end}.
     *
     * @param text  the value to cut, may be null
     * @param begin index of the first character to keep
     * @param end   index after the last character to keep
     * @return the slice, or an empty string if {@code text} is null or too short
     */
    private static String slice(String text, int begin, int end) {
        if (text == null || text.length() <= begin) {
            return "";
        }
        return text.substring(begin, Math.min(end, text.length()));
    }

    /**
     * Wraps a description and a table in a padded box for use as a tab body.
     *
     * @param description text shown above the table
     * @param table       the table to display
     * @return the tab content
     */
    private static VBox tabContent(String description, TableView<RankRow> table) {
        VBox box = new VBox(10, new Label(description), table);
        box.setPadding(new Insets(10));
        return box;
    }

    /**
     * Loads the logged-in user's streaming history into the table.
     *
     * <p>Clears the table when no user is logged in. On a database error, the message
     * is shown as the table placeholder.
     *
     * @param table            the table to fill
     * @param streamRepository source of the history rows
     * @param session          supplies the logged-in user's id
     */
    private static void loadHistory(TableView<RankRow> table, StreamRepository streamRepository, Session session) {
        Integer userId = session.getUserId();
        if (userId == null) {
            table.getItems().clear();
            return;
        }
        try {
            table.setItems(FXCollections.observableArrayList(streamRepository.getStreamHistory(userId)));
        } catch (SQLException e) {
            // Show the failure in the table placeholder instead of breaking the page.
            table.getItems().clear();
            table.setPlaceholder(new Label("Could not load history: " + e.getMessage()));
        }
    }

}
