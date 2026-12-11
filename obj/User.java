package obj;

/**
 * A user account returned by a successful login.
 */
public class User {
    private final int id;
    private final boolean admin;

    /**
     * Creates a user.
     *
     * @param id the {@code user_id} from the {@code user} table
     * @param admin true if the user is listed in the {@code administrator} table
     */
    public User(int id, boolean admin) {
        this.id = id;
        this.admin = admin;
    }

    /**
     * Returns the user's ID.
     *
     * @return the {@code user_id}
     */
    public int getId() {
        return id;
    }

    /**
     * Returns whether the user is an admin.
     *
     * @return true for admins, false for members
     */
    public boolean isAdmin() {
        return admin;
    }
}
