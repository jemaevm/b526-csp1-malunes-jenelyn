package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.service.SongService;
import java.util.List;
import java.util.Scanner;

// Personal playlist menu for the currently logged-in USER.
public class MyPlaylistView {
    private final PlaylistService playlistService;
    private final SongService songService;
    private final Scanner scanner;

    public MyPlaylistView(PlaylistService playlistService, SongService songService, Scanner scanner) {
        this.playlistService = playlistService;
        this.songService = songService;
        this.scanner = scanner;
    }

    public void handleMenu(User user) {
        while (true) {
            ConsoleHelper.clearScreen();
            printMenu(user);
            int choice = ConsoleHelper.readInt(scanner, "Choose an option: ");

            switch (choice) {
                case 1 -> {
                    showActive(user.getId());
                    ConsoleHelper.pause(scanner);
                }
                case 2 -> {
                    createPlaylist(user.getId());
                    ConsoleHelper.pause(scanner);
                }
                case 3 -> {
                    renamePlaylist(user.getId());
                    ConsoleHelper.pause(scanner);
                }
                case 4 -> {
                    searchPlaylists(user.getId());
                    ConsoleHelper.pause(scanner);
                }
                case 5 -> {
                    viewSongs(user.getId());
                    ConsoleHelper.pause(scanner);
                }
                case 6 -> {
                    addSong(user.getId());
                    ConsoleHelper.pause(scanner);
                }
                case 7 -> {
                    removeSong(user.getId());
                    ConsoleHelper.pause(scanner);
                }
                case 8 -> {
                    archivePlaylist(user.getId());
                    ConsoleHelper.pause(scanner);
                }
                case 9 -> {
                    restorePlaylist(user.getId());
                    ConsoleHelper.pause(scanner);
                }
                case 10 -> {
                    deletePlaylist(user.getId());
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

    private void printMenu(User user) {
        System.out.println("=== MY PLAYLISTS ===");
        System.out.println("Account: " + user.getUsername());
        System.out.println("1. View Active Playlists");
        System.out.println("2. Create Playlist");
        System.out.println("3. Rename Playlist");
        System.out.println("4. Search My Playlists");
        System.out.println("5. View Songs in Playlist");
        System.out.println("6. Add Song to Playlist");
        System.out.println("7. Remove Song from Playlist");
        System.out.println("8. Archive Playlist");
        System.out.println("9. Restore Playlist");
        System.out.println("10. Delete Playlist");
        System.out.println("0. Back");
    }

    private void showActive(int userId) {
        printPlaylistTable("----- Active Playlists -----",
                playlistService.getActivePlaylistsByUser(userId),
                "No active playlists yet.");
    }

    private void showArchived(int userId) {
        printPlaylistTable("----- Archived Playlists -----",
                playlistService.getArchivedPlaylistsByUser(userId),
                "No archived playlists.");
    }

    private void createPlaylist(int userId) {
        System.out.println("\n=== CREATE PLAYLIST ===");
        System.out.print("Playlist name: ");
        String name = scanner.nextLine();

        boolean created = playlistService.createPlaylist(name, userId);
        System.out.println(created ? "Playlist created successfully." : "Playlist was not created.");
    }

    private void renamePlaylist(int userId) {
        System.out.println("\n=== RENAME PLAYLIST ===");
        showActive(userId);
        int playlistId = ConsoleHelper.readInt(scanner, "Playlist ID: ");
        Playlist playlist = findOwnedEditablePlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        System.out.print("New name (Enter to keep [" + playlist.getName() + "]): ");
        String newName = scanner.nextLine().trim();
        if (newName.isEmpty()) {
            newName = playlist.getName();
        }

        boolean updated = playlistService.updatePlaylist(playlistId, newName, userId);
        System.out.println(updated ? "Playlist updated successfully." : "Playlist was not updated.");
    }

    private void searchPlaylists(int userId) {
        System.out.println("\n=== SEARCH MY PLAYLISTS ===");
        System.out.print("Keyword: ");
        String keyword = scanner.nextLine();
        printPlaylistTable("----- Playlist Results -----",
                playlistService.searchPlaylistsByUser(keyword, userId),
                "No playlists matched your search.");
    }

    private void viewSongs(int userId) {
        System.out.println("\n=== VIEW PLAYLIST SONGS ===");
        showActive(userId);
        int playlistId = ConsoleHelper.readInt(scanner, "Playlist ID: ");
        Playlist playlist = findOwnedEditablePlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        printSongTable("----- Songs in " + playlist.getName() + " -----",
                playlistService.getSongsInPlaylist(playlistId),
                "This playlist is empty.");
    }

    private void addSong(int userId) {
        System.out.println("\n=== ADD SONG TO PLAYLIST ===");
        showActive(userId);
        int playlistId = ConsoleHelper.readInt(scanner, "Playlist ID: ");
        Playlist playlist = findOwnedEditablePlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        printSongTable("----- Catalog Songs -----",
                songService.getAllActiveSongs(),
                "No active catalog songs found.");
        int songId = ConsoleHelper.readInt(scanner, "Song ID to add: ");
        boolean added = playlistService.addSongToPlaylist(playlistId, songId);
        System.out.println(added
                ? "Song added successfully."
                : "Song was not added. It may already be in the playlist or the ID may be wrong.");
    }

    private void removeSong(int userId) {
        System.out.println("\n=== REMOVE SONG FROM PLAYLIST ===");
        showActive(userId);
        int playlistId = ConsoleHelper.readInt(scanner, "Playlist ID: ");
        Playlist playlist = findOwnedEditablePlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        List<Song> songs = playlistService.getSongsInPlaylist(playlistId);
        printSongTable("----- Songs in " + playlist.getName() + " -----", songs, "This playlist is empty.");
        if (songs == null || songs.isEmpty()) {
            return;
        }

        int songId = ConsoleHelper.readInt(scanner, "Song ID to remove: ");
        boolean removed = playlistService.removeSongFromPlaylist(playlistId, songId);
        System.out.println(removed ? "Song removed successfully." : "Song was not removed.");
    }

    private void archivePlaylist(int userId) {
        System.out.println("\n=== ARCHIVE PLAYLIST ===");
        showActive(userId);
        int playlistId = ConsoleHelper.readInt(scanner, "Playlist ID to archive: ");
        Playlist playlist = findOwnedEditablePlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        boolean archived = playlistService.archivePlaylist(playlistId);
        System.out.println(archived ? "Playlist archived successfully." : "Playlist was not archived.");
    }

    private void restorePlaylist(int userId) {
        System.out.println("\n=== RESTORE PLAYLIST ===");
        showArchived(userId);
        List<Playlist> archived = playlistService.getArchivedPlaylistsByUser(userId);
        if (archived == null || archived.isEmpty()) {
            return;
        }

        int playlistId = ConsoleHelper.readInt(scanner, "Playlist ID to restore: ");
        Playlist playlist = findOwnedPlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        boolean restored = playlistService.restorePlaylist(playlistId);
        System.out.println(restored ? "Playlist restored successfully." : "Playlist was not restored.");
    }

    private void deletePlaylist(int userId) {
        System.out.println("\n=== DELETE PLAYLIST ===");
        showActive(userId);
        int playlistId = ConsoleHelper.readInt(scanner, "Playlist ID to delete permanently: ");
        Playlist playlist = findOwnedPlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        boolean deleted = playlistService.deletePlaylist(playlistId);
        System.out.println(deleted ? "Playlist deleted permanently." : "Playlist was not deleted.");
    }

    private Playlist findOwnedPlaylist(int playlistId, int userId) {
        Playlist playlist = playlistService.getPlaylistByIdAndUser(playlistId, userId);
        if (playlist == null) {
            System.out.println("Playlist not found in your account.");
        }
        return playlist;
    }

    private Playlist findOwnedEditablePlaylist(int playlistId, int userId) {
        Playlist playlist = findOwnedPlaylist(playlistId, userId);
        if (playlist == null) {
            return null;
        }
        if (playlist.isArchived()) {
            System.out.println("Archived playlists must be restored before editing.");
            return null;
        }
        return playlist;
    }

    private void printPlaylistTable(String title, List<Playlist> playlists, String emptyMessage) {
        String border = "+------+---------------------------+--------------------+";
        System.out.println("\n" + title);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-18s |%n", "ID", "Playlist Name", "Owner Username");
        System.out.println(border);

        if (playlists == null || playlists.isEmpty()) {
            System.out.printf("| %-53s |%n", ConsoleHelper.shorten(emptyMessage, 53));
            System.out.println(border);
            return;
        }

        for (Playlist playlist : playlists) {
            System.out.printf("| %-4d | %-25s | %-18s |%n",
                    playlist.getId(),
                    ConsoleHelper.shorten(playlist.getName(), 25),
                    ConsoleHelper.shorten(playlist.getUsername(), 18));
        }
        System.out.println(border);
    }

    private void printSongTable(String title, List<Song> songs, String emptyMessage) {
        String border = "+------+---------------------------+-----------------+------------+---------------------------+";
        System.out.println("\n" + title);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-15s | %-10s | %-25s |%n",
                "ID", "Song Title", "Genre", "Length", "Album Name");
        System.out.println(border);

        if (songs == null || songs.isEmpty()) {
            System.out.printf("| %-91s |%n", ConsoleHelper.shorten(emptyMessage, 91));
            System.out.println(border);
            return;
        }

        for (Song song : songs) {
            System.out.printf("| %-4d | %-25s | %-15s | %-10s | %-25s |%n",
                    song.getId(),
                    ConsoleHelper.shorten(song.getTitle(), 25),
                    ConsoleHelper.shorten(song.getGenre(), 15),
                    ConsoleHelper.shorten(song.getLength(), 10),
                    ConsoleHelper.shorten(song.getAlbumName(), 25));
        }
        System.out.println(border);
    }
}
