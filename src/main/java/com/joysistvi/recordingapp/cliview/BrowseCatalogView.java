package com.joysistvi.recordingapp.cliview;

import java.util.Scanner;

// Read-only catalog browser for normal user accounts.
public class BrowseCatalogView {
    private final ArtistView artistView;
    private final AlbumView albumView;
    private final SongView songView;
    private final Scanner scanner;

    public BrowseCatalogView(ArtistView artistView, AlbumView albumView, SongView songView, Scanner scanner) {
        this.artistView = artistView;
        this.albumView = albumView;
        this.songView = songView;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            ConsoleHelper.clearScreen();
            System.out.println("=== BROWSE MUSIC CATALOG ===");
            System.out.println("1. Artists");
            System.out.println("2. Albums");
            System.out.println("3. Songs");
            System.out.println("4. Search Artists");
            System.out.println("5. Search Albums");
            System.out.println("6. Search Songs");
            System.out.println("0. Back");

            int choice = ConsoleHelper.readInt(scanner, "Choose an option: ");
            switch (choice) {
                case 1 -> {
                    artistView.displayAllArtists();
                    ConsoleHelper.pause(scanner);
                }
                case 2 -> {
                    albumView.displayAllAlbums();
                    ConsoleHelper.pause(scanner);
                }
                case 3 -> {
                    songView.displayAllSongs();
                    ConsoleHelper.pause(scanner);
                }
                case 4 -> {
                    artistView.promptSearchArtists();
                    ConsoleHelper.pause(scanner);
                }
                case 5 -> {
                    albumView.promptSearchAlbums();
                    ConsoleHelper.pause(scanner);
                }
                case 6 -> {
                    songView.promptSearchSongs();
                    ConsoleHelper.pause(scanner);
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid option. Please try again.");
                    ConsoleHelper.pause(scanner);
                }
            }
        }
    }
}
