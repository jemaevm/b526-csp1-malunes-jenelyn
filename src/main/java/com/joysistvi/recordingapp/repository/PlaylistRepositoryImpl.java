package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlaylistRepositoryImpl implements PlaylistRepository {

    private final DbConnection dbConnection;

    public PlaylistRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Playlist> findAllActive() {
        List<Playlist> playlists = new ArrayList<>();
        String sql = "SELECT playlists.id AS playlist_id, playlists.name AS playlist_name, playlists.user_id, "
                + "users.username, playlists.is_archived AS playlist_archived "
                + "FROM playlists "
                + "JOIN users ON playlists.user_id = users.id "
                + "WHERE playlists.is_archived = 0 ORDER BY playlists.id ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                playlists.add(toPlaylist(resultSet));
            }
        } catch (SQLException e) {
            System.out.println("Playlist repository error in findAllActive: " + e.getMessage());
        }
        return playlists;
    }

    @Override
    public List<Playlist> findAllArchived() {
        List<Playlist> playlists = new ArrayList<>();
        String sql = "SELECT playlists.id AS playlist_id, playlists.name AS playlist_name, playlists.user_id, "
                + "users.username, playlists.is_archived AS playlist_archived "
                + "FROM playlists "
                + "JOIN users ON playlists.user_id = users.id "
                + "WHERE playlists.is_archived = 1 ORDER BY playlists.id ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                playlists.add(toPlaylist(resultSet));
            }
        } catch (SQLException e) {
            System.out.println("Playlist repository error in findAllArchived: " + e.getMessage());
        }
        return playlists;
    }

    @Override
    public boolean save(Playlist playlist) {
        String sql = "INSERT INTO playlists (name, user_id) VALUES (?, ?)";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, playlist.getName());
            statement.setInt(2, playlist.getUserId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Playlist repository error in save: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Playlist playlist) {
        String sql = "UPDATE playlists SET name = ?, user_id = ? WHERE id = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, playlist.getName());
            statement.setInt(2, playlist.getUserId());
            statement.setInt(3, playlist.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Playlist repository error in update: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM playlists WHERE id = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Playlist repository error in deleteById: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        String sql = "UPDATE playlists SET is_archived = 1 WHERE id = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Playlist repository error in archiveById: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreById(int id) {
        String sql = "UPDATE playlists SET is_archived = 0 WHERE id = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Playlist repository error in restoreById: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Playlist> searchByName(String keyword) {
        List<Playlist> playlists = new ArrayList<>();
        String sql = "SELECT playlists.id AS playlist_id, playlists.name AS playlist_name, playlists.user_id, "
                + "users.username, playlists.is_archived AS playlist_archived "
                + "FROM playlists "
                + "JOIN users ON playlists.user_id = users.id "
                + "WHERE playlists.is_archived = 0 AND playlists.name LIKE ? "
                + "ORDER BY playlists.id ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + keyword + "%");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    playlists.add(toPlaylist(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("Playlist repository error in searchByName: " + e.getMessage());
        }
        return playlists;
    }

    @Override
    public Playlist findById(int id) {
        String sql = "SELECT playlists.id AS playlist_id, playlists.name AS playlist_name, playlists.user_id, "
                + "users.username, playlists.is_archived AS playlist_archived "
                + "FROM playlists "
                + "JOIN users ON playlists.user_id = users.id "
                + "WHERE playlists.id = ? AND playlists.is_archived = 0";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return toPlaylist(resultSet);
                }
            }
        } catch (SQLException e) {
            System.out.println("Playlist repository error in findById: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Playlist> findAllActiveByUserId(int userId) {
        List<Playlist> playlists = new ArrayList<>();
        String sql = "SELECT playlists.id AS playlist_id, playlists.name AS playlist_name, playlists.user_id, "
                + "users.username, playlists.is_archived AS playlist_archived "
                + "FROM playlists "
                + "JOIN users ON playlists.user_id = users.id "
                + "WHERE playlists.is_archived = 0 AND playlists.user_id = ? "
                + "ORDER BY playlists.id ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    playlists.add(toPlaylist(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("Playlist repository error in findAllActiveByUserId: " + e.getMessage());
        }
        return playlists;
    }

    @Override
    public List<Playlist> findAllArchivedByUserId(int userId) {
        List<Playlist> playlists = new ArrayList<>();
        String sql = "SELECT playlists.id AS playlist_id, playlists.name AS playlist_name, playlists.user_id, "
                + "users.username, playlists.is_archived AS playlist_archived "
                + "FROM playlists "
                + "JOIN users ON playlists.user_id = users.id "
                + "WHERE playlists.is_archived = 1 AND playlists.user_id = ? "
                + "ORDER BY playlists.id ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    playlists.add(toPlaylist(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("Playlist repository error in findAllArchivedByUserId: " + e.getMessage());
        }
        return playlists;
    }

    @Override
    public List<Playlist> searchByNameAndUserId(String keyword, int userId) {
        List<Playlist> playlists = new ArrayList<>();
        String sql = "SELECT playlists.id AS playlist_id, playlists.name AS playlist_name, playlists.user_id, "
                + "users.username, playlists.is_archived AS playlist_archived "
                + "FROM playlists "
                + "JOIN users ON playlists.user_id = users.id "
                + "WHERE playlists.is_archived = 0 AND playlists.user_id = ? AND playlists.name LIKE ? "
                + "ORDER BY playlists.id ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setString(2, "%" + keyword + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    playlists.add(toPlaylist(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("Playlist repository error in searchByNameAndUserId: " + e.getMessage());
        }
        return playlists;
    }

    @Override
    public Playlist findByIdAndUserId(int id, int userId) {
        String sql = "SELECT playlists.id AS playlist_id, playlists.name AS playlist_name, playlists.user_id, "
                + "users.username, playlists.is_archived AS playlist_archived "
                + "FROM playlists "
                + "JOIN users ON playlists.user_id = users.id "
                + "WHERE playlists.id = ? AND playlists.user_id = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return toPlaylist(resultSet);
                }
            }
        } catch (SQLException e) {
            System.out.println("Playlist repository error in findByIdAndUserId: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Song> findSongsByPlaylistId(int playlistId) {
        List<Song> songs = new ArrayList<>();
        String sql = "SELECT songs.id, songs.title, songs.genre, songs.length, songs.album_id, "
                + "albums.name AS album_name, songs.is_archived "
                + "FROM playlist_songs "
                + "JOIN songs ON playlist_songs.song_id = songs.id "
                + "JOIN albums ON songs.album_id = albums.id "
                + "WHERE playlist_songs.playlist_id = ? AND songs.is_archived = 0 "
                + "ORDER BY songs.title ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, playlistId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    songs.add(new Song(
                            resultSet.getInt("id"),
                            resultSet.getString("title"),
                            resultSet.getString("genre"),
                            resultSet.getString("length"),
                            resultSet.getInt("album_id"),
                            resultSet.getString("album_name"),
                            resultSet.getBoolean("is_archived")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Playlist repository error in findSongsByPlaylistId: " + e.getMessage());
        }
        return songs;
    }

    @Override
    public boolean addSongToPlaylist(int playlistId, int songId) {
        String sql = "INSERT IGNORE INTO playlist_songs (playlist_id, song_id) VALUES (?, ?)";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, playlistId);
            statement.setInt(2, songId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Playlist repository error in addSongToPlaylist: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean removeSongFromPlaylist(int playlistId, int songId) {
        String sql = "DELETE FROM playlist_songs WHERE playlist_id = ? AND song_id = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, playlistId);
            statement.setInt(2, songId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Playlist repository error in removeSongFromPlaylist: " + e.getMessage());
            return false;
        }
    }

    private Playlist toPlaylist(ResultSet resultSet) throws SQLException {
        return new Playlist(
                resultSet.getInt("playlist_id"),
                resultSet.getString("playlist_name"),
                resultSet.getInt("user_id"),
                resultSet.getString("username"),
                resultSet.getBoolean("playlist_archived")
        );
    }
}
