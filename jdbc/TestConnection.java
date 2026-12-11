package jdbc;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * Sanity check that {@code .env} is configured correctly and the database is reachable.
 * <p>
 * Run with {@code mvn compile exec:java}.
 */
/** Manual check that the database connection works; prints server details. */
public class TestConnection {

    /**
     * Connects to the local database and prints its metadata.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        /* Initialize the database connection handler for the local target */
        DatabaseConnection database = new DatabaseConnection(DatabaseConnection.Target.LOCAL);
        /* Declare the connection object */
        Connection connection = null;
        
        /* Attempt to connect and print metadata */
        try {
            System.out.println("Connecting to the database...");
            connection = database.getConnection();

            /* Retrieve the database metadata and print */
            DatabaseMetaData meta = connection.getMetaData();
            System.out.println("Connected!");
            System.out.println("Product: " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
            System.out.println("URL: " + meta.getURL());
            System.out.println("User: " + meta.getUserName());

        }
        /* Catch SQL exceptions */
        catch (SQLException sqlException) {
            sqlException.printStackTrace();
            System.exit(1);
        }

        /* Catch any other exceptions */
        catch (Exception exception) {
            exception.printStackTrace();
            System.exit(1);
        }
        /* Ensure the connection is closed in case of an exception */
        finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}

