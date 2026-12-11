package gui;

import javafx.application.HostServices;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import java.sql.SQLException;
import repo.StreamRepository;
import obj.Song;

/**
 * Shared layout helpers so every page is built the same way.
 */
final class PageLayout {

    private PageLayout() {
    }

    /**
     * Creates a centered page container with the given background color.
     *
     * @param backgroundColor the CSS color name for the background
     * @return an empty page container
     */
    static VBox page(String backgroundColor) {
        VBox page = new VBox(10);
        page.setStyle("-fx-background-color: " + backgroundColor + ";");
        page.setAlignment(Pos.CENTER);
        page.setPadding(new Insets(20));
        return page;
    }

    /**
     * Creates a bold Arial label used for titles and section headings.
     *
     * @param text the label text
     * @param size the font size
     * @return the styled label
     */
    static Label heading(String text, int size) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, FontPosture.REGULAR, size));
        return label;
    }

    /**
     * Creates a table column that shows each song's URL as a link that opens in the default browser.
     * Values that are not {@code http} or {@code https} URLs are shown as plain text.
     *
     * @param header the column heading
     * @param hostServices used to open the link in the browser
     * @return the configured column
     */
    static TableColumn<Song, String> linkColumn(String header, HostServices hostServices, StreamRepository streamRepository, Session session) {
        TableColumn<Song, String> column = new TableColumn<>(header);
        column.setCellValueFactory(new PropertyValueFactory<Song, String>("hyperLink"));
        column.setCellFactory(tableColumn -> new TableCell<Song, String>() {
            private final Hyperlink link = new Hyperlink();

            {
                link.setOnAction(event -> {
                    Song song = getTableRow().getItem();
                    Integer userId = session.getUserId();
                    if (userId != null) {
                        try {
                            streamRepository.recordStream(userId, song.getSongId());
                        } catch (SQLException e) {
                            /* The link still opens if the stream cannot be recorded */
                        }
                    }
                    hostServices.showDocument(getItem());
                });
            }

            @Override
            protected void updateItem(String url, boolean empty) {
                super.updateItem(url, empty);
                if (empty || url == null) {
                    setText(null);
                } else if (isWebUrl(url)) {
                    link.setText(url);
                    // Cells are reused for other rows, so the visited color must not carry over.
                    link.setVisited(false);
                    setText(null);
                    setGraphic(link);
                } else {
                    setText(url);
                }
            }
        });
        return column;
    }

    /**
     * Returns whether a value is a web address that is safe to hand to the browser.
     *
     * @param url the value to check
     * @return true for {@code http} and {@code https} URLs
     */
    private static boolean isWebUrl(String url) {
        String lower = url.trim().toLowerCase();
        return lower.startsWith("https://") || lower.startsWith("http://");
    }
}
