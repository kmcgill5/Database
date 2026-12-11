package repo;
import jdbc.DatabaseConnection;
import jdbc.SqlScripts;
import obj.Profile;
import obj.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Checks login credentials against and adds accounts to the {@code user} table.
 * <p>
 * There is no role column. A user is an admin if their {@code user_id} appears in the
 * {@code administrator} table.
 */
public class UserRepository {

    private static final String AUTHENTICATE_SQL = SqlScripts.load("app_user_authenticate.sql");
    private static final String USERNAME_EXISTS_SQL = SqlScripts.load("app_user_username_exists.sql");
    private static final String CREATE_USER_SQL = SqlScripts.load("app_user_create.sql");
    private static final String CREATE_MEMBER_SQL = SqlScripts.load("app_member_create.sql");
    private static final String SELECT_PROFILE_SQL = SqlScripts.load("app_user_profile_select.sql");
    private static final String UPDATE_PROFILE_SQL = SqlScripts.load("app_user_profile_update.sql");
    private static final String UPDATE_PASSWORD_SQL = SqlScripts.load("app_user_password_update.sql");
    private static final String USERNAME_TAKEN_BY_OTHER_SQL = SqlScripts.load("app_user_username_taken_by_other.sql");
    private static final String UPDATE_PLAN_SQL = SqlScripts.load("app_member_plan_update.sql");
    private static final String SELECT_PLANS_SQL = SqlScripts.load("app_subscription_plans.sql");
    private static final String ADMIN_REMOVE_USER_SQL = SqlScripts.load("admin_user_remove.sql");
    private static final String LOGIN_INSERT_SQL = SqlScripts.load("app_login_insert.sql");
    private static final String LOGOUT_DELETE_SQL = SqlScripts.load("app_logout_delete.sql");


    private final DatabaseConnection database;

    /**
     * Creates a repository that reads through the given connection source.
     *
     * @param database the connection provider
     */
    public UserRepository(DatabaseConnection database) {
        this.database = database;
    }

    /**
     * Returns the user for an offline test account. The IDs match the seed data in {@code Dump.sql}.
     *
     * @param username the login name
     * @param password the password
     * @return the mock user, or {@code null} for unknown credentials
     */
    private static User mockUser(String username, String password) {
        if (username.equals("admin") && password.equals("admin"))
            return new User(1, true);
        if (username.equals("member") && password.equals("member"))
            return new User(2, false);
        return null;
    }

    /**
     * Authenticates a login and returns the matching user.
     * <p>
     * In offline mode, only {@code admin/admin} and {@code member/member} are accepted.
     *
     * @param username the login name
     * @param password the password
     * @return the user, or {@code null} if the credentials are wrong
     * @throws SQLException if the database query fails
     */
    public User authenticate(String username, String password) throws SQLException {
        if (database.isOffline()) {
            return mockUser(username, password);
        }

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(AUTHENTICATE_SQL)) {
            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return new User(resultSet.getInt("user_id"), resultSet.getBoolean("is_admin"));
            }
        }
    }

    /** Saves a new member account; returns false if the username is already taken. */
    public boolean createUser(String name, String email, String address, Long phone,
                              String username, String password) throws SQLException {
        try (Connection connection = database.getConnection()) {
            if (usernameExists(connection, username)) {
                return false;
            }
            boolean oldAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                int userId;
                try (PreparedStatement statement = connection.prepareStatement(CREATE_USER_SQL, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, name);
                    statement.setString(2, email);
                    statement.setString(3, address);
                    if (phone == null) {
                        statement.setNull(4, Types.BIGINT);
                    } else {
                        statement.setLong(4, phone);
                    }
                    statement.setString(5, username);
                    statement.setString(6, password);
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No user ID was generated for " + username);
                        }
                        userId = keys.getInt(1);
                    }
                }
                // Every account is a member, so playlists and streams can reference it.
                try (PreparedStatement statement = connection.prepareStatement(CREATE_MEMBER_SQL)) {
                    statement.setInt(1, userId);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(oldAutoCommit);
            }
            return true;
        }
    }

    /**
     * Checks whether a username is already used by an account.
     *
     * @param connection an open connection
     * @param username the login name to look for
     * @return {@code true} if an account already uses the username
     * @throws SQLException if the database query fails
     */
    private static boolean usernameExists(Connection connection, String username) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(USERNAME_EXISTS_SQL)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1) == 1;
            }
        }
    }

    /** Loads a user's profile; offline mode returns fixed sample data. */
    public Profile getProfile(int userId) throws SQLException {
        if (database.isOffline()) {
            return userId == 1
                    ? new Profile("admin", "admin@example.com", "12 Falcon Lane", 1234567890L, "admin", null)
                    : new Profile("Offline Member", "member@example.com", "1 Mock Street", null, "member", "Single");
        }

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_PROFILE_SQL)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                long phone = resultSet.getLong("phone");
                Long phoneOrNull = resultSet.wasNull() ? null : phone;
                return new Profile(
                        resultSet.getString("name"),
                        resultSet.getString("email"),
                        resultSet.getString("address"),
                        phoneOrNull,
                        resultSet.getString("username"),
                        resultSet.getString("plan"));
            }
        }
    }

    /** Returns the subscription plan names for the plan dropdown. */
    public List<String> getPlans() throws SQLException {
        List<String> plans = new ArrayList<>();
        if (database.isOffline()) {
            plans.add("Single");
            plans.add("Triple");
            return plans;
        }
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_PLANS_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                plans.add(resultSet.getString("name"));
            }
        }
        return plans;
    }
    /** Updates a user's profile and plan. */
    public boolean updateProfile(int userId, String name, String email, String address, Long phone,
                                 String username, String plan) throws SQLException {
        requireOnline();
        try (Connection connection = database.getConnection()) {
            if (usernameTakenByOther(connection, username, userId)) {
                return false;
            }
            boolean oldAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(UPDATE_PROFILE_SQL)) {
                    statement.setString(1, name);
                    statement.setString(2, email);
                    statement.setString(3, address);
                    if (phone == null) {
                        statement.setNull(4, Types.BIGINT);
                    } else {
                        statement.setLong(4, phone);
                    }
                    statement.setString(5, username);
                    statement.setInt(6, userId);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("No user with ID " + userId);
                    }
                }
                if (plan != null) {
                    try (PreparedStatement statement = connection.prepareStatement(UPDATE_PLAN_SQL)) {
                        statement.setString(1, plan);
                        statement.setInt(2, userId);
                        statement.executeUpdate();
                    }
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(oldAutoCommit);
            }
            return true;
        }
    }

    /** Changes the password only when the current password matches. */
    public boolean changePassword(int userId, String currentPassword, String newPassword) throws SQLException {
        requireOnline();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_PASSWORD_SQL)) {
            statement.setString(1, newPassword);
            statement.setInt(2, userId);
            statement.setString(3, currentPassword);
            return statement.executeUpdate() == 1;
        }
    }

    /* True if another account already uses this username */
    private static boolean usernameTakenByOther(Connection connection, String username, int userId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(USERNAME_TAKEN_BY_OTHER_SQL)) {
            statement.setString(1, username);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1) == 1;
            }
        }
    }

    /* Throws in offline mode, where profile changes are not saved */
    private void requireOnline() throws SQLException {
        if (database.isOffline()) {
            throw new SQLException("Profile changes need a database connection (offline mode).");
        }
    }

    /** Deletes a user; throws if no user has that ID. */
    public void adminRemoveUser(int userId) throws SQLException {
        requireOnline();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(ADMIN_REMOVE_USER_SQL)) {
            statement.setInt(1, userId);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("No user with ID " + userId);
            }
        }
    }

    public void endLogin(Integer loginId) throws SQLException {
        if (loginId == null || database.isOffline()) {
            return;
        }
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(LOGOUT_DELETE_SQL)) {
            statement.setInt(1, loginId);
            statement.executeUpdate();
        }
    }


    public Integer startLogin(int userId) throws SQLException {
        if (database.isOffline()) {
            return null;
        }
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(LOGIN_INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }



}


