package gui;

import obj.User;

/**
 * Holds the user who is logged in. Pages are built before login, so they read this at action time.
 */
public class Session {
    private User currentUser;
    private Integer loginId;

    /* loginId is the active_login row to close on logout; null for admins */
    public void start(User user, Integer loginId) {
        currentUser = user;
        this.loginId = loginId;
    }

    public void end() {
        currentUser = null;
        loginId = null;
    }

    public Integer getLoginId() { return loginId; }
    /**
     * Returns the logged-in user's ID.
     *
     * @return the user ID, or {@code null} if nobody is logged in
     */
    public Integer getUserId() {
        return currentUser == null ? null : currentUser.getId();
    }

    /**
     * Returns whether a user is logged in.
     *
     * @return true if a user is logged in
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Returns whether the logged-in user is an admin.
     *
     * @return true if a logged-in user is an admin
     */
    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }
}
