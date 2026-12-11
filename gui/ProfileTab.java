package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import obj.Profile;
import repo.UserRepository;

import java.sql.SQLException;
import java.util.List;

//this is a tab for editing profile details

public class ProfileTab {
    private static final int MAX_LENGTH = 45;

    private final UserRepository userRepository;
    private final Session session;

    private final VBox root = new VBox(10);
    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField addressField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField usernameField = new TextField();
    private final ComboBox<String> planBox = new ComboBox<>();
    private final Label planLabel = new Label("Subscription plan");
    private final Label profileMessage = new Label();

    private final PasswordField currentPasswordField = new PasswordField();
    private final PasswordField newPasswordField = new PasswordField();
    private final PasswordField confirmPasswordField = new PasswordField();
    private final Label passwordMessage = new Label();

    /* Builds the profile tab for the signed-in user */
    public ProfileTab(UserRepository userRepository, Session session) {
        this.userRepository = userRepository;
        this.session = session;

        phoneField.setPromptText("Digits only (optional)");
        currentPasswordField.setPromptText("Current password");
        newPasswordField.setPromptText("New password");
        confirmPasswordField.setPromptText("Confirm new password");

        GridPane details = new GridPane();
        details.setHgap(10);
        details.setVgap(8);
        int row = 0;
        details.addRow(row++, new Label("Full name"), nameField);
        details.addRow(row++, new Label("Email"), emailField);
        details.addRow(row++, new Label("Address"), addressField);
        details.addRow(row++, new Label("Phone"), phoneField);
        details.addRow(row++, new Label("Username"), usernameField);
        details.addRow(row, planLabel, planBox);
        nameField.setPrefWidth(260);

        Button saveButton = new Button("Save changes");
        saveButton.setOnAction(event -> save());
        Button resetButton = new Button("Undo changes");
        resetButton.setOnAction(event -> load());
        HBox profileButtons = new HBox(10, saveButton, resetButton);
        profileButtons.setAlignment(Pos.CENTER_LEFT);

        GridPane passwords = new GridPane();
        passwords.setHgap(10);
        passwords.setVgap(8);
        passwords.addRow(0, new Label("Current password"), currentPasswordField);
        passwords.addRow(1, new Label("New password"), newPasswordField);
        passwords.addRow(2, new Label("Confirm new password"), confirmPasswordField);

        Button passwordButton = new Button("Change password");
        passwordButton.setOnAction(event -> changePassword());

        root.setPadding(new Insets(10));
        root.getChildren().addAll(
                PageLayout.heading("Account details", 13), details, profileButtons, profileMessage,
                new Separator(),
                PageLayout.heading("Change password", 13), passwords, passwordButton, passwordMessage);
    }


    /**
     * Returns the form, ready to place inside a tab.
     *
     * @return the tab content
     */
    public VBox getRoot() {
        return root;
    }

    /**
     * Fills the form from the database, discarding unsaved edits.
     */
    public void load() {
        profileMessage.setText("");
        passwordMessage.setText("");
        clearPasswords();
        Integer userId = session.getUserId();
        if (userId == null) {
            setFields(null);
            return;
        }
        try {
            Profile profile = userRepository.getProfile(userId);
            if (profile == null) {
                setFields(null);
                profileMessage.setText("Could not find your account.");
                return;
            }
            boolean member = profile.getPlan() != null;
            if (member && planBox.getItems().isEmpty()) {
                List<String> plans = userRepository.getPlans();
                planBox.getItems().setAll(plans);
            }
            setFields(profile);
        } catch (SQLException e) {
            profileMessage.setText("Could not load your profile: " + e.getMessage());
        }
    }

    /**
     * Shows a profile in the fields, or clears them when {@code profile} is null.
     * The plan row is shown only for members.
     *
     * @param profile the profile to show, or {@code null}
     */
    private void setFields(Profile profile) {
        nameField.setText(profile == null ? "" : profile.getName());
        emailField.setText(profile == null ? "" : profile.getEmail());
        addressField.setText(profile == null ? "" : profile.getAddress());
        phoneField.setText(profile == null || profile.getPhone() == null ? "" : profile.getPhone().toString());
        usernameField.setText(profile == null ? "" : profile.getUsername());

        boolean member = profile != null && profile.getPlan() != null;
        planBox.setValue(member ? profile.getPlan() : null);
        planLabel.setVisible(member);
        planLabel.setManaged(member);
        planBox.setVisible(member);
        planBox.setManaged(member);
    }

    /**
     * Validates the form and saves it.
     */
    private void save() {
        Integer userId = session.getUserId();
        if (userId == null) {
            profileMessage.setText("Log in to edit your profile.");
            return;
        }
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();
        String phoneText = phoneField.getText().trim();
        String username = usernameField.getText().trim();
        String plan = planBox.isVisible() ? planBox.getValue() : null;

        if (name.isEmpty() || email.isEmpty() || address.isEmpty() || username.isEmpty()) {
            profileMessage.setText("Please fill in every field except phone.");
            return;
        }
        if (name.length() > MAX_LENGTH || email.length() > MAX_LENGTH
                || address.length() > MAX_LENGTH || username.length() > MAX_LENGTH) {
            profileMessage.setText("Each field can be at most " + MAX_LENGTH + " characters.");
            return;
        }
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            profileMessage.setText("Please enter a valid email address.");
            return;
        }
        if (!phoneText.isEmpty() && !phoneText.matches("\\d{1,18}")) {
            profileMessage.setText("Phone must be digits only.");
            return;
        }
        if (planBox.isVisible() && plan == null) {
            profileMessage.setText("Please choose a subscription plan.");
            return;
        }
        Long phone = phoneText.isEmpty() ? null : Long.valueOf(phoneText);

        try {
            if (userRepository.updateProfile(userId, name, email, address, phone, username, plan)) {
                profileMessage.setText("Profile saved.");
            } else {
                profileMessage.setText("That username is already taken.");
            }
        } catch (SQLException e) {
            profileMessage.setText("Couldn't save your profile: " + e.getMessage());
        }
    }

    /**
     * Checks the password fields and changes the password.
     */
    private void changePassword() {
        Integer userId = session.getUserId();
        if (userId == null) {
            passwordMessage.setText("Log in to change your password.");
            return;
        }
        String current = currentPasswordField.getText();
        String next = newPasswordField.getText();
        if (current.isEmpty() || next.isEmpty()) {
            passwordMessage.setText("Enter your current and new password.");
            return;
        }
        if (!next.equals(confirmPasswordField.getText())) {
            passwordMessage.setText("The new passwords don't match.");
            return;
        }
        if (next.length() > MAX_LENGTH) {
            passwordMessage.setText("Password can be at most " + MAX_LENGTH + " characters.");
            return;
        }
        try {
            if (userRepository.changePassword(userId, current, next)) {
                clearPasswords();
                passwordMessage.setText("Password changed.");
            } else {
                passwordMessage.setText("Your current password is incorrect.");
            }
        } catch (SQLException e) {
            passwordMessage.setText("Couldn't change your password: " + e.getMessage());
        }
    }

    /* Empties the three password fields */
    private void clearPasswords() {
        currentPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();
    }
}

