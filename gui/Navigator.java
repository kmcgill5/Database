package gui;

import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Switches the stage between registered page scenes.
 */
public class Navigator {
    /**
     * Navigation option for the browse page.
     */
    public static final String BROWSE = "Browse Collection";

    /**
     * Navigation option for the logout page.
     */
    public static final String LOGOUT = "Logout";


    /**
     * Navigation option for the login page, shown when nobody is logged in.
     */
    public static final String LOGIN = "Login";

    /**
     * Navigation target for the create user page.
     */
    public static final String CREATE_USER = "Create user";

    /**
     * Navigation option for the user info page.
     */
    public static final String USER_INFO = "User Info";

    /**
     * Navigation option for the playlists page.
     */
    public static final String PLAYLISTS = "Playlists";

    /**
     * Navigation option for the admin page.
     */
    public static final String ADMIN = "Admin";

    private final Stage stage;
    private final Session session;
    private final Map<String, Scene> scenes = new HashMap<>();
    private final Map<String, Runnable> onShowActions = new HashMap<>();
    private final List<Runnable> afterAnyShowActions = new ArrayList<>();

    /* Creates a navigator that switches scenes on the given stage */
    public Navigator(Stage stage, Session session) {
        this.stage = stage;
        this.session = session;
    }

    /* Stores a scene under its page name */
    public void register(String page, Scene scene) {
        scenes.put(page, scene);
    }

    /**
     * Sets an action that runs each time the page is shown, for example to reload its data.
     *
     * @param page the page to watch
     * @param action the action to run after the page is shown
     */
    public void onShow(String page, Runnable action) {
        onShowActions.put(page, action);
    }

    /* Switches to a page and runs its refresh actions; non-admins cannot open Admin */
    public void show(String page) {
        if (ADMIN.equals(page) && !session.isAdmin()) {
            return;
        }
        stage.setScene(scenes.get(page));
        afterAnyShowActions.forEach(Runnable::run);
        Runnable action = onShowActions.get(page);
        if (action != null) {
            action.run();
        }
    }

    /**
     * Sets an action that runs after every page switch, for example to refresh the side menu.
     *
     * @param action the action to run
     */
    public void onAnyShow(Runnable action) {
        afterAnyShowActions.add(action);
    }
}
