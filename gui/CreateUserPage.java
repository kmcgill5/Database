package gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import repo.UserRepository;

/** Page for creating a member account. */
public class CreateUserPage {

    /**
     * Builds the create user page, where a new member account is saved.
     *
     * @param userRepository used to save the new account
     * @param navigator used to return to the login page
     * @param admin indicates if an admin is creating the account, negating the navigation back to login
     * @return the create user page
     */
    public static VBox create(UserRepository userRepository, Navigator navigator, boolean admin) {
        Label title = PageLayout.heading("Create an account", 18);

        Label nameLabel = PageLayout.heading("Full name", 12);
        TextField nameField = new TextField();
        nameField.setPromptText("Enter your full name");

        Label emailLabel = PageLayout.heading("Email", 12);
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");

        Label addressLabel = PageLayout.heading("Address", 12);
        TextField addressField = new TextField();
        addressField.setPromptText("Enter your address");

        Label phoneLabel = PageLayout.heading("Phone (optional)", 12);
        TextField phoneField = new TextField();
        phoneField.setPromptText("Digits only");

        Label usernameLabel = PageLayout.heading("Username", 12);
        TextField usernameField = new TextField();
        usernameField.setPromptText("Choose a username");

        Label passwordLabel = PageLayout.heading("Password", 12);
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Choose a password");

        Label messageLabel = new Label();

        Button createButton = new Button("Create account");
        createButton.setOnAction(event -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String address = addressField.getText().trim();
            String phoneText = phoneField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            /* Validate that every field except phone is filled and that phone is digits only */
            if (name.isEmpty() || email.isEmpty() || address.isEmpty() || username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please fill in every field except phone.");
                return;
            }
            if (!phoneText.isEmpty() && !phoneText.matches("\\d{1,18}")) {
                messageLabel.setText("Phone must be digits only.");
                return;
            }
            Long phone = phoneText.isEmpty() ? null : Long.valueOf(phoneText);

            /* Save the account, then return to login. Stay here if the username is taken. */
            try {
                if (userRepository.createUser(name, email, address, phone, username, password)) {
                    if (!admin)
                        navigator.show(Navigator.LOGIN);
                } else {
                    messageLabel.setText("That username is already taken.");
                }
            } catch (Exception e) {
                messageLabel.setText("Couldn't create the account: " + e.getMessage());
            }
        });

        if (admin) {
            return AdminPage.section("Add Member",
                    AdminPage.form(new String[] {"Full name", "Email", "Address", "Phone (optional)", "Username", "Password"},
                            nameField, emailField, addressField, phoneField, usernameField, passwordField),
                    createButton, messageLabel);
        }

        Button backButton = new Button("Back to login");
        backButton.setOnAction(event -> navigator.show(Navigator.LOGIN));

        HBox buttons = new HBox(10, createButton, backButton);
        buttons.setAlignment(Pos.CENTER);

        VBox createUserPage = PageLayout.page("lightblue");
        createUserPage.getChildren().addAll(
                title,
                nameLabel,
                nameField,
                emailLabel,
                emailField,
                addressLabel,
                addressField,
                phoneLabel,
                phoneField,
                usernameLabel,
                usernameField,
                passwordLabel,
                passwordField
        );

        createUserPage.getChildren().addAll(buttons, messageLabel);

        return createUserPage;
    }
}
