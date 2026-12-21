package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.service.SongService;
import java.util.List;
import java.util.Scanner;

public class PlaylistView {
    private final PlaylistService playlistService;
    private final SongService songService;
    private final Scanner scanner;

    public PlaylistView(PlaylistService playlistService, SongService songService, Scanner scanner) {
        this.playlistService = playlistService;
        this.songService = songService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            ConsoleHelper.clearScreen();
            printPlaylistMenu();
            int choice = promptForInt("Choose an option: ");

            switch (choice) {
                case 1 -> {
                    displayAllPlaylists();
                    pressEnterToContinue();
                }
                case 2 -> {
                    promptCreatePlaylist();
                    pressEnterToContinue();
                }
                case 3 -> {
                    promptUpdatePlaylist();
                    pressEnterToContinue();
                }
                case 4 -> {
                    promptSearchPlaylists();
                    pressEnterToContinue();
                }
                case 5 -> {
                    promptArchivePlaylist();
                    pressEnterToContinue();
                }
                case 6 -> {
                    promptRestorePlaylist();
                    pressEnterToContinue();
                }
                case 7 -> {
                    promptDeletePlaylist();
                    pressEnterToContinue();
                }
                case 8 -> {
                    promptViewPlaylistSongs();
                    pressEnterToContinue();
                }
                case 9 -> {
                    promptAddSongToPlaylist();
                    pressEnterToContinue();
                }
                case 10 -> {
                    promptRemoveSongFromPlaylist();
                    pressEnterToContinue();
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    public void displayAllPlaylists() {
        printPlaylistTable("\n----- Active Playlists -----",
                playlistService.getAllActivePlaylists(), "No active playlists found.");
    }

    public void displayArchivedPlaylists() {
        printPlaylistTable("\n----- Archived Playlists -----",
                playlistService.getAllArchivedPlaylists(), "No archived playlists found.");
    }

    public void promptCreatePlaylist() {
        System.out.println("\n=== CREATE Playlist ===");
        System.out.print("Playlist name: ");
        String name = scanner.nextLine();
        int userId = promptForInt("Owner user ID: ");

        boolean created = playlistService.createPlaylist(name, userId);
        if (created) {
            System.out.println("Playlist '" + name.trim() + "' created successfully!");
        } else {
            System.out.println("Playlist was not created.");
        }
    }

    public void promptUpdatePlaylist() {
        System.out.println("\n=== UPDATE Playlist ===");
        displayAllPlaylists();
        int id = promptForInt("Enter playlist ID to update: ");

        Playlist current = playlistService.getPlaylistById(id);
        if (current == null) {
            System.out.println("Playlist not found or invalid ID.");
            return;
        }

        System.out.print("New playlist name [" + current.getName() + "] (Enter to keep): ");
        String nameInput = scanner.nextLine();
        String name = nameInput.trim().isEmpty() ? current.getName() : nameInput.trim();
        int userId = promptForOptionalInt(
                "New owner user ID [" + current.getUserId() + "] (Enter to keep): ",
                current.getUserId());

        boolean updated = playlistService.updatePlaylist(id, name, userId);
        if (updated) {
            System.out.println("Playlist updated successfully!");
        } else {
            System.out.println("Playlist was not updated.");
        }
    }

    public void promptDeletePlaylist() {
        System.out.println("\n=== DELETE Playlist ===");
        displayAllPlaylists();
        int id = promptForInt("Enter playlist ID to permanently delete: ");

        boolean deleted = playlistService.deletePlaylist(id);
        if (deleted) {
            System.out.println("Playlist ID " + id + " deleted successfully!");
        } else {
            System.out.println("Playlist was not deleted.");
        }
    }

    public void promptArchivePlaylist() {
        System.out.println("\n=== ARCHIVE Playlist ===");
        displayAllPlaylists();
        int id = promptForInt("Enter playlist ID to archive: ");

        boolean archived = playlistService.archivePlaylist(id);
        if (archived) {
            System.out.println("Playlist ID " + id + " archived successfully!");
        } else {
            System.out.println("Playlist was not archived.");
        }
    }

    public void promptRestorePlaylist() {
        System.out.println("\n=== RESTORE Playlist ===");
        List<Playlist> archivedPlaylists = playlistService.getAllArchivedPlaylists();
        printPlaylistTable("\n----- Archived Playlists -----", archivedPlaylists, "No archived playlists found.");

        if (archivedPlaylists == null || archivedPlaylists.isEmpty()) {
            System.out.println("There are no archived playlists to restore.");
            return;
        }

        int id = promptForInt("Enter playlist ID to restore: ");
        boolean restored = playlistService.restorePlaylist(id);
        if (restored) {
            System.out.println("Playlist ID " + id + " restored successfully!");
        } else {
            System.out.println("Playlist was not restored.");
        }
    }

    public void promptSearchPlaylists() {
        System.out.println("\n=== SEARCH Playlists ===");
        System.out.print("Enter playlist name keyword: ");
        String keyword = scanner.nextLine();

        List<Playlist> matches = playlistService.searchPlaylists(keyword);
        printPlaylistTable("\n----- Playlist Search Results ('" + keyword.trim() + "') -----",
                matches, "No matching active playlists found.");
    }

    public void promptViewPlaylistSongs() {
        System.out.println("\n=== VIEW PLAYLIST SONGS ===");
        displayAllPlaylists();
        int playlistId = promptForInt("Playlist ID: ");
        Playlist playlist = playlistService.getPlaylistById(playlistId);
        if (playlist == null) {
            System.out.println("Playlist not found or invalid ID.");
            return;
        }

        printSongTable("\n----- Songs in " + playlist.getName() + " -----",
                playlistService.getSongsInPlaylist(playlistId),
                "This playlist is empty.");
    }

    public void promptAddSongToPlaylist() {
        System.out.println("\n=== ADD SONG TO PLAYLIST ===");
        displayAllPlaylists();
        int playlistId = promptForInt("Playlist ID: ");
        Playlist playlist = playlistService.getPlaylistById(playlistId);
        if (playlist == null) {
            System.out.println("Playlist not found or invalid ID.");
            return;
        }

        printSongTable("\n----- Catalog Songs -----",
                songService.getAllActiveSongs(),
                "No active catalog songs found.");
        int songId = promptForInt("Song ID to add: ");
        boolean added = playlistService.addSongToPlaylist(playlistId, songId);
        System.out.println(added
                ? "Song added successfully."
                : "Song was not added. It may already be in the playlist or the ID may be wrong.");
    }

    public void promptRemoveSongFromPlaylist() {
        System.out.println("\n=== REMOVE SONG FROM PLAYLIST ===");
        displayAllPlaylists();
        int playlistId = promptForInt("Playlist ID: ");
        Playlist playlist = playlistService.getPlaylistById(playlistId);
        if (playlist == null) {
            System.out.println("Playlist not found or invalid ID.");
            return;
        }

        List<Song> songs = playlistService.getSongsInPlaylist(playlistId);
        printSongTable("\n----- Songs in " + playlist.getName() + " -----", songs, "This playlist is empty.");
        if (songs == null || songs.isEmpty()) {
            return;
        }

        int songId = promptForInt("Song ID to remove: ");
        boolean removed = playlistService.removeSongFromPlaylist(playlistId, songId);
        System.out.println(removed ? "Song removed successfully." : "Song was not removed.");
    }

    private void printPlaylistMenu() {
        System.out.println("=== PLAYLIST MANAGEMENT ===");
        System.out.println("1. View All Active Playlists");
        System.out.println("2. Create Playlist");
        System.out.println("3. Update Playlist");
        System.out.println("4. Search Playlists");
        System.out.println("5. Archive Playlist");
        System.out.println("6. Restore Playlist");
        System.out.println("7. Delete Playlist");
        System.out.println("8. View Songs in Playlist");
        System.out.println("9. Add Song to Playlist");
        System.out.println("10. Remove Song from Playlist");
        System.out.println("0. Back");
    }

    private void printPlaylistTable(String header, List<Playlist> playlists, String emptyMessage) {
        String border = "+------+---------------------------+---------+--------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-7s | %-18s |%n", "ID", "Playlist Name", "User ID", "Owner Username");
        System.out.println(border);

        if (playlists == null || playlists.isEmpty()) {
            String message = emptyMessage == null || emptyMessage.isEmpty() ? "No playlists found." : emptyMessage;
            System.out.printf("| %-63s |%n", truncate(message, 63));
            System.out.println(border);
            return;
        }

        for (Playlist playlist : playlists) {
            String name = playlist.getName() == null ? "" : playlist.getName();
            String username = playlist.getUsername() == null ? "" : playlist.getUsername();
            System.out.printf("| %-4d | %-25s | %-7d | %-18s |%n",
                    playlist.getId(),
                    truncate(name, 25),
                    playlist.getUserId(),
                    truncate(username, 18));
        }
        System.out.println(border);
    }

    private void printSongTable(String header, List<Song> songs, String emptyMessage) {
        String border = "+------+---------------------------+-----------------+------------+---------------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-15s | %-10s | %-25s |%n",
                "ID", "Song Title", "Genre", "Length", "Album Name");
        System.out.println(border);

        if (songs == null || songs.isEmpty()) {
            System.out.printf("| %-91s |%n", truncate(emptyMessage, 91));
            System.out.println(border);
            return;
        }

        for (Song song : songs) {
            System.out.printf("| %-4d | %-25s | %-15s | %-10s | %-25s |%n",
                    song.getId(),
                    truncate(song.getTitle(), 25),
                    truncate(song.getGenre(), 15),
                    truncate(song.getLength(), 10),
                    truncate(song.getAlbumName(), 25));
        }
        System.out.println(border);
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        if (maxLength <= 3) {
            return text.substring(0, maxLength);
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private int promptForInt(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    private int promptForOptionalInt(String promptMessage, int currentValue) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }
}
