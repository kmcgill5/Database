package gui;

import jdbc.DatabaseConnection;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

import java.sql.Connection;
import java.sql.SQLException;

/** Startup dialog that picks and tests the database connection. */
public class DatabaseChooser {

    /**
     * Asks which database to use and repeats until one can be reached or the user quits.
     *
     * @return the connected database, or {@code null} if the user quits
     */
    public static DatabaseConnection choose() {
        /* Ask the user which database to use */
        ButtonType awsButton = new ButtonType("Landen's AWS");
        ButtonType localButton = new ButtonType("Local instance");
        ButtonType quitButton = new ButtonType("Quit", ButtonBar.ButtonData.CANCEL_CLOSE);

        /* Repeat until a connection is established or the user quits */
        while (true) {
            ButtonType selected = askForDatabase(awsButton, localButton, quitButton);
            /* Handle the quit option */
            if (selected == quitButton) {
                return null;
            }

            /* Determine the target database based on the user's selection */
            DatabaseConnection.Target target = selected == localButton ? DatabaseConnection.Target.LOCAL: DatabaseConnection.Target.AWS;
            DatabaseConnection candidate = new DatabaseConnection(target);

            /* Attempt to connect to the selected database */
            try (Connection ignored = candidate.getConnection()) {
                return candidate;
            } catch (SQLException | IllegalStateException e) {
                showConnectionError(target, e);
            }
        }
    }

    /**
     * Shows the database choice dialog and returns the button the user picked.
     *
     * @param awsButton the button for Landen's AWS
     * @param localButton the button for the local instance
     * @param quitButton the button that quits, also used when the dialog is closed
     * @return the button the user picked
     */
    private static ButtonType askForDatabase(ButtonType awsButton, ButtonType localButton, ButtonType quitButton) {
        Alert choice = new Alert(Alert.AlertType.NONE,
                "Which database should the app use?", awsButton, localButton, quitButton);
        choice.setTitle("Database");
        choice.setHeaderText("Select a database");
        choice.setResizable(true);
        choice.getDialogPane().setMinWidth(480);
        return choice.showAndWait().orElse(quitButton);
    }

    /**
     * Shows an error dialog for a failed connection attempt.
     *
     * @param target the database that could not be reached
     * @param e the exception raised while connecting
     */
    private static void showConnectionError(DatabaseConnection.Target target, Exception e) {
        Alert error = new Alert(Alert.AlertType.ERROR, e.getMessage());
        error.setTitle("Connection failed");
        error.setHeaderText("Could not connect to "
                + (target == DatabaseConnection.Target.LOCAL ? "the local instance" : "Landen's AWS"));
        error.showAndWait();
    }
}
