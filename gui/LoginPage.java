package gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import obj.User;
import repo.UserRepository;
import java.sql.SQLException;

/** Login page that checks credentials and opens the admin or browse page. */
public class LoginPage {

    /**
     * Builds the login page.
     *
     * @param userRepository used to check credentials
     * @param navigator used to move to the admin or browse page after login
     * @param session records the user who logs in
     * @return the login page
     */
    public static VBox create(UserRepository userRepository, Navigator navigator, Session session) {
        /* Create the title label for the login page */
        Label title = PageLayout.heading("Music Player Project: name TBD", 18);

        /* Create the username label and input field */
        // There seems to be a fair amount of functionality missing from the refactor. The logout page does not redirect to make you sign in again, and anyone can see all the playlists. We might need to look at everything with Seth after DB.
        Label usernameLabel = PageLayout.heading("Username", 12);
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");

        /* Create the password label and input field */
        Label passwordLabel = PageLayout.heading("Password", 12);
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");

        /* Create the message label for displaying login feedback */
        Label messageLabel = new Label();

        /* Create the login button and its action handler */
        Button loginButton = new Button("Login");
        loginButton.setOnAction(event ->
                handleLogin(usernameField.getText(), passwordField.getText(),
                        messageLabel, userRepository, navigator, session));

        /* Create the button that opens the create user page, beside the login button */
        Button createUserButton = new Button("Create user");
        createUserButton.setOnAction(event -> navigator.show(Navigator.CREATE_USER));
        HBox buttons = new HBox(10, loginButton, createUserButton);
        buttons.setAlignment(Pos.CENTER);

        /* Create the layout for the login page */
        VBox loginPage = PageLayout.page("lightblue");

        /* Add all components to the layout */
        loginPage.getChildren().addAll(
                title,
                usernameLabel,
                usernameField,
                passwordLabel,
                passwordField,
                buttons,
                messageLabel
        );

        // clears the users login credentials from the page.

        navigator.onShow(Navigator.LOGIN, () -> {
            usernameField.clear();
            passwordField.clear();
            messageLabel.setText("");
        });

        return loginPage;
    }

    /**
     * Handles the login process by validating the input fields, authenticating the user,
     * and navigating to the appropriate page based on the user's role.
     *
     * @param username the entered username
     * @param password the entered password
     * @param messageLabel the label for displaying feedback messages
     * @param userRepository the repository used for user authentication
     * @param navigator used to navigate to different pages after login
     * @param session records the user who logs in
     */
    private static void handleLogin(String username, String password, Label messageLabel,
                                    UserRepository userRepository, Navigator navigator, Session session) {
        /* Validate that both username and password fields are filled */
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter both fields.");
            return;
        }

        User user;
        /* Authenticate the user */
        try {
            user = userRepository.authenticate(username, password);
        } catch (Exception e) {
            messageLabel.setText("Couldn't reach the database: " + e.getMessage());
            return;
        }

        /* Check the authentication result, remember the user, and navigate accordingly */
        if (user == null) {
            messageLabel.setText("Incorrect username or password.");
        } else {
        Integer loginId = null;
        if (!user.isAdmin()) {
            try {
                loginId = userRepository.startLogin(user.getId());
            } catch (SQLException e) {
                // 45000 is the error the member_login_limit trigger raises
                messageLabel.setText("45000".equals(e.getSQLState())
                        ? e.getMessage()
                        : "Couldn't start the session: " + e.getMessage());
                return;
            }
        }
        session.start(user, loginId);
        navigateByRole(user, navigator);
    }
    }

    /**
     * Opens the admin page for admins and the browse page for everyone else.
     *
     * @param user the user returned by authentication
     * @param navigator used to move to the chosen page
     */
    private static void navigateByRole(User user, Navigator navigator) {
        if (user.isAdmin()) {
            navigator.show(Navigator.ADMIN);
        } else {
            navigator.show(Navigator.BROWSE);
        }
    }
}
