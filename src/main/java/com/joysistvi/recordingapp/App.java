package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.cliview.AlbumView;
import com.joysistvi.recordingapp.cliview.ArtistView;
import com.joysistvi.recordingapp.cliview.BrowseCatalogView;
import com.joysistvi.recordingapp.cliview.ConsoleHelper;
import com.joysistvi.recordingapp.cliview.MyPlaylistView;
import com.joysistvi.recordingapp.cliview.PlaylistView;
import com.joysistvi.recordingapp.cliview.SongView;
import com.joysistvi.recordingapp.cliview.UserView;
import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.AlbumRepositoryImpl;
import com.joysistvi.recordingapp.repository.ArtistRepository;
import com.joysistvi.recordingapp.repository.ArtistRepositoryImpl;
import com.joysistvi.recordingapp.repository.PlaylistRepository;
import com.joysistvi.recordingapp.repository.PlaylistRepositoryImpl;
import com.joysistvi.recordingapp.repository.SongRepository;
import com.joysistvi.recordingapp.repository.SongRepositoryImpl;
import com.joysistvi.recordingapp.repository.UserRepository;
import com.joysistvi.recordingapp.repository.UserRepositoryImpl;
import com.joysistvi.recordingapp.service.AlbumService;
import com.joysistvi.recordingapp.service.AlbumServiceImpl;
import com.joysistvi.recordingapp.service.ArtistService;
import com.joysistvi.recordingapp.service.ArtistServiceImpl;
import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.service.PlaylistServiceImpl;
import com.joysistvi.recordingapp.service.SongService;
import com.joysistvi.recordingapp.service.SongServiceImpl;
import com.joysistvi.recordingapp.service.UserService;
import com.joysistvi.recordingapp.service.UserServiceImpl;
import java.util.Scanner;

// Starting point and simple role-based menu router.
public class App {

    private final Scanner scanner;
    private final SongView songView;
    private final ArtistView artistView;
    private final AlbumView albumView;
    private final PlaylistView playlistView;
    private final UserView userView;
    private final BrowseCatalogView browseCatalogView;
    private final MyPlaylistView myPlaylistView;

    public App(Scanner scanner, SongView songView, ArtistView artistView, AlbumView albumView,
               PlaylistView playlistView, UserView userView,
               BrowseCatalogView browseCatalogView, MyPlaylistView myPlaylistView) {
        this.scanner = scanner;
        this.songView = songView;
        this.artistView = artistView;
        this.albumView = albumView;
        this.playlistView = playlistView;
        this.userView = userView;
        this.browseCatalogView = browseCatalogView;
        this.myPlaylistView = myPlaylistView;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DbConnection db = new DbConnection();

        ArtistRepository artistRepository = new ArtistRepositoryImpl(db);
        AlbumRepository albumRepository = new AlbumRepositoryImpl(db);
        SongRepository songRepository = new SongRepositoryImpl(db);
        UserRepository userRepository = new UserRepositoryImpl(db);
        PlaylistRepository playlistRepository = new PlaylistRepositoryImpl(db);

        ArtistService artistService = new ArtistServiceImpl(artistRepository);
        AlbumService albumService = new AlbumServiceImpl(albumRepository, artistRepository);
        SongService songService = new SongServiceImpl(songRepository, albumRepository);
        UserService userService = new UserServiceImpl(userRepository);
        PlaylistService playlistService = new PlaylistServiceImpl(playlistRepository, userRepository, songRepository);

        ArtistView artistView = new ArtistView(artistService, scanner);
        AlbumView albumView = new AlbumView(albumService, scanner);
        SongView songView = new SongView(songService, scanner);
        PlaylistView playlistView = new PlaylistView(playlistService, songService, scanner);
        UserView userView = new UserView(userService, scanner);
        BrowseCatalogView browseCatalogView = new BrowseCatalogView(artistView, albumView, songView, scanner);
        MyPlaylistView myPlaylistView = new MyPlaylistView(playlistService, songService, scanner);

        App app = new App(scanner, songView, artistView, albumView, playlistView,
                userView, browseCatalogView, myPlaylistView);
        app.run();
    }

    public void run() {
        boolean running = true;
        while (running) {
            ConsoleHelper.clearScreen();
            printAuthenticationMenu();
            int choice = ConsoleHelper.readInt(scanner, "Choose an option: ");

            switch (choice) {
                case 1 -> {
                    User loggedIn = userView.promptLogin();
                    if (loggedIn == null) {
                        ConsoleHelper.pause(scanner);
                    } else {
                        ConsoleHelper.pause(scanner);
                        if (isAdmin(loggedIn)) {
                            showAdminDashboard(loggedIn);
                        } else {
                            showUserDashboard(loggedIn);
                        }
                        System.out.println("Logout successful. Returning to the authentication menu.");
                        ConsoleHelper.pause(scanner);
                    }
                }
                case 2 -> {
                    userView.promptCreateUser();
                    ConsoleHelper.pause(scanner);
                }
                case 0 -> {
                    System.out.println("Thank you for using Recording Studio. Goodbye!");
                    running = false;
                }
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    ConsoleHelper.pause(scanner);
                }
            }
        }
    }

    private void printAuthenticationMenu() {
        System.out.println("=== RECORDING STUDIO ===");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("0. Exit");
    }

    private void showAdminDashboard(User admin) {
        while (true) {
            ConsoleHelper.clearScreen();
            System.out.println("=== ADMIN DASHBOARD ===");
            System.out.println("Account: " + admin.getUsername() + " (ADMIN)");
            System.out.println("1. Song Management");
            System.out.println("2. Artist Management");
            System.out.println("3. Album Management");
            System.out.println("4. Playlist Management");
            System.out.println("5. Users Management");
            System.out.println("0. Logout");

            int choice = ConsoleHelper.readInt(scanner, "Choose an option: ");
            switch (choice) {
                case 1 -> songView.handleMenu();
                case 2 -> artistView.handleMenu();
                case 3 -> albumView.handleMenu();
                case 4 -> playlistView.handleMenu();
                case 5 -> userView.handleMenu();
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    ConsoleHelper.pause(scanner);
                }
            }
        }
    }

    private void showUserDashboard(User user) {
        while (true) {
            ConsoleHelper.clearScreen();
            System.out.println("=== USER DASHBOARD ===");
            System.out.println("Account: " + user.getUsername() + " (USER)");
            System.out.println("1. Browse Music Catalog");
            System.out.println("2. My Playlists");
            System.out.println("0. Logout");

            int choice = ConsoleHelper.readInt(scanner, "Choose an option: ");
            switch (choice) {
                case 1 -> browseCatalogView.handleMenu();
                case 2 -> myPlaylistView.handleMenu(user);
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    ConsoleHelper.pause(scanner);
                }
            }
        }
    }

    private boolean isAdmin(User user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }
}
