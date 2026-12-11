package jdbc;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Creates JDBC connections to Landen's AWS RDS database or the local database.
 * <p>
 * Credentials are read from a {@code .env} file so they are never committed to source control.
 */
public class DatabaseConnection {

    /**
     * JDBC driver class name, the same one used in the class examples.
     */
    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";

    /**
     * The database the app connects to, chosen at startup.
     */
    public enum Target {
        /**
         * Landen's AWS RDS instance, configured by the {@code DB_*} settings.
         */
        AWS,
        /**
         * A database on this machine, configured by the {@code LOCAL_DB_*} settings.
         */
        LOCAL
    }

    /**
     * The settings loaded from the {@code .env} file and environment variables.
     */
    private final Dotenv dotenv;

    /**
     * The target database for this connection.
     */
    private final Target target;

    /**
     * Constructs a new database connection handler for the specified target.
     * Loads configuration from {@code .env} (optional) and environment variables.
     *
     * @param target the database to connect to
     */
    public DatabaseConnection(Target target) {
        this.dotenv = Dotenv.configure().ignoreIfMissing().load();
        this.target = target;
    }

    /**
     * Returns the database this connection targets.
     *
     * @return the chosen target
     */
    public Target getTarget() {
        return target;
    }

    /**
     * Returns whether the app runs against mock data instead of the database.
     *
     * @return always {@code false}, since both startup choices use a database
     */
    public boolean isOffline() {
        return false;
    }

    /**
     * Opens a new connection to the MySQL database for the chosen target.
     * The caller is responsible for closing the returned connection.
     *
     * @return an open JDBC connection
     * @throws SQLException if the driver is missing or the connection fails or times out
     */
    public Connection getConnection() throws SQLException {
        /* Determine the prefix for environment variables based on the target */
        String prefix = target == Target.LOCAL ? "LOCAL_" : "";
        /* Build the JDBC URL, which reads the host, port, and database name */
        String url = buildUrl(prefix);
        /* Read the username and password from the environment */
        String user = require(prefix + "DB_USER");
        String password = require(prefix + "DB_PASSWORD");

        loadDriver();
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Builds the JDBC URL from the host, port, and database name settings.
     *
     * @param prefix the environment variable prefix for the target, either {@code LOCAL_} or empty
     * @return the JDBC URL
     */
    private String buildUrl(String prefix) {
        /* Read the connection parameters from the environment */
        String host = require(prefix + "DB_HOST");
        /* Default to port 3306 if not specified */
        String port = dotenv.get(prefix + "DB_PORT", "3306");
        /* Read the database name from the environment */
        String name = require(prefix + "DB_NAME");

        /* connectTimeout makes an unreachable host fail after 5 seconds */
        return "jdbc:mysql://" + host + ":" + port + "/" + name
                + "?allowMultiQueries=true&useLegacyDatetimeCode=false&serverTimezone=America/New_York&connectTimeout=5000";
    }

    /**
     * Loads the JDBC driver class.
     *
     * @throws SQLException if the driver class is not on the classpath
     */
    private static void loadDriver() throws SQLException {
        try {
            Class.forName(JDBC_DRIVER); // load database driver class
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC driver not found: " + e.getMessage());
        }
    }

    /**
     * Returns a required configuration value.
     *
     * @param key the setting name, for example {@code DB_HOST}
     * @return the non-blank value
     * @throws IllegalStateException if the value is missing or blank
     */
    private String require(String key) {
        /* Retrieve the value from the environment */
        String value = dotenv.get(key);

        /* Check if the value is missing or blank */
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing " + key + " in .env file");
        }
        return value;
    }
}

