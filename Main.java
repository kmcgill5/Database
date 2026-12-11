import jdbc.DatabaseConnection;
import repo.PlaylistRepository;
import repo.SongRepository;
import repo.StreamRepository;
import repo.UserRepository;
import gui.AdminPage;
import gui.BrowsePage;
import gui.CreateUserPage;
import gui.DatabaseChooser;
import gui.LoginPage;
import gui.LogoutPage;
import gui.Navigator;
import gui.PlaylistsPage;
import gui.Session;
import gui.Sidebar;
import gui.UserInfoPage;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * JavaFX entry point. Connects to a database and shows the pages from the gui package.
 */
public class Main extends Application {

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments, passed through to {@code launch}
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Connects to a database, builds every page up front, and shows the login scene.
     *
     * @param primaryStage the window provided by the JavaFX runtime
     */
    @Override
    public void start(Stage primaryStage) {
        DatabaseConnection database = DatabaseChooser.choose();
        if (database == null) {
            Platform.exit();
            return;
        }
        SongRepository songRepository = new SongRepository(database);
        UserRepository userRepository = new UserRepository(database);
        StreamRepository streamRepository = new StreamRepository(database);
        PlaylistRepository playlistRepository = new PlaylistRepository(database);

        primaryStage.setTitle("Music Player Project");

        Session session = new Session();
        Navigator navigator = new Navigator(primaryStage, session);
        navigator.register(Navigator.LOGIN,
                new Scene(LoginPage.create(userRepository, navigator, session), 350, 300));
        navigator.register(Navigator.CREATE_USER,
                new Scene(CreateUserPage.create(userRepository, navigator, false), 360, 620));
        /* Pages are built now, before login; they read Session only when used */
        registerPages(navigator, session, songRepository, streamRepository, playlistRepository, userRepository, getHostServices());

        navigator.show(Navigator.LOGIN);
        primaryStage.show();

        // this logs the user out on the "X" button click
        primaryStage.setOnCloseRequest(event -> {
            try {
                userRepository.endLogin(session.getLoginId());
            } catch (SQLException ignored) {
                // the 12-hour expiry cleans it up
            }
        });
    }

    /**
     * Builds every page and registers it with the navigator.
     *
     * @param navigator the navigator that switches between pages
     * @param session the login state shared by the pages
     * @param songRepository used by the browse and admin pages
     * @param streamRepository used by the admin page
     * @param playlistRepository used by the playlists page
     * @param hostServices used by the browse and playlists pages to open song hyperlinks
     */
    private static void registerPages(Navigator navigator, Session session, SongRepository songRepository,
                                      StreamRepository streamRepository, PlaylistRepository playlistRepository,
                                      UserRepository userRepository, HostServices hostServices) {
        navigator.register(Navigator.BROWSE,
                pageScene(BrowsePage.create(navigator, songRepository, streamRepository, session, hostServices), navigator, session));
        navigator.register(Navigator.USER_INFO,
                pageScene(UserInfoPage.create(navigator, streamRepository, userRepository, session), navigator, session));
        navigator.register(Navigator.PLAYLISTS,
                pageScene(PlaylistsPage.create(playlistRepository, streamRepository, navigator, session, hostServices), navigator, session));
        navigator.register(Navigator.ADMIN,
                pageScene(AdminPage.createAdminPage(streamRepository, songRepository, userRepository, navigator), navigator, session));
        navigator.register(Navigator.LOGOUT, pageScene(LogoutPage.create(navigator, session, userRepository), navigator, session));
    }

    /**
     * Wraps a page in a scene with the side menu at the standard page size.
     *
     * @param content the page to show
     * @param navigator used by the side menu to switch pages
     * @param session used by the side menu to show the Admin and Login or Logout options
     * @return a scene that holds the page and its side menu
     */
    private static Scene pageScene(Parent content, Navigator navigator, Session session) {
        return new Scene(Sidebar.wrap(content, navigator, session), 830, 600);
    }

}


