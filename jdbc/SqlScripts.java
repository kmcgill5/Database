package jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Loads SQL statements from the {@code scripts} folder on the classpath.
 */
public final class SqlScripts {

    /* Static helper only; use load */
    private SqlScripts() {
    }

    /**
     * Reads a script from the {@code scripts} folder.
     *
     * @param fileName the script file name, for example {@code app_playlist_count.sql}
     * @return the script text without surrounding whitespace
     * @throws IllegalStateException if the script is missing or cannot be read
     */
    public static String load(String fileName) {
        try (InputStream in = SqlScripts.class.getResourceAsStream("/scripts/" + fileName)) {
            if (in == null) {
                throw new IllegalStateException("Missing SQL script: " + fileName);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            throw new IllegalStateException("Could not read SQL script: " + fileName, e);
        }
    }
}
