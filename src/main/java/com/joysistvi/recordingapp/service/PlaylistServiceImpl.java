package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.repository.PlaylistRepository;
import com.joysistvi.recordingapp.repository.SongRepository;
import com.joysistvi.recordingapp.repository.UserRepository;
import java.util.Collections;
import java.util.List;

public class PlaylistServiceImpl implements PlaylistService {
    private final PlaylistRepository playlistRepository;
    private final UserRepository userRepository;
    private final SongRepository songRepository;

    public PlaylistServiceImpl(PlaylistRepository playlistRepository) {
        this(playlistRepository, null, null);
    }

    public PlaylistServiceImpl(PlaylistRepository playlistRepository, UserRepository userRepository) {
        this(playlistRepository, userRepository, null);
    }

    public PlaylistServiceImpl(PlaylistRepository playlistRepository, UserRepository userRepository, SongRepository songRepository) {
        this.playlistRepository = playlistRepository;
        this.userRepository = userRepository;
        this.songRepository = songRepository;
    }

    @Override
    public List<Playlist> getAllActivePlaylists() {
        return playlistRepository.findAllActive();
    }

    @Override
    public List<Playlist> getAllArchivedPlaylists() {
        return playlistRepository.findAllArchived();
    }

    @Override
    public Playlist getPlaylistById(int id) {
        if (hasInvalidId(id)) {
            return null;
        }
        return playlistRepository.findById(id);
    }

    @Override
    public boolean createPlaylist(String name, int userId) {
        if (!hasValidPlaylistInput(name, userId)) {
            return false;
        }
        return playlistRepository.save(new Playlist(name.trim(), userId));
    }

    @Override
    public boolean updatePlaylist(int id, String name, int userId) {
        if (hasInvalidId(id) || !hasValidPlaylistInput(name, userId)) {
            return false;
        }
        return playlistRepository.update(new Playlist(id, name.trim(), userId));
    }

    @Override
    public boolean deletePlaylist(int id) {
        if (hasInvalidId(id)) {
            return false;
        }
        return playlistRepository.deleteById(id);
    }

    @Override
    public boolean archivePlaylist(int id) {
        if (hasInvalidId(id)) {
            return false;
        }
        return playlistRepository.archiveById(id);
    }

    @Override
    public boolean restorePlaylist(int id) {
        if (hasInvalidId(id)) {
            return false;
        }
        return playlistRepository.restoreById(id);
    }

    @Override
    public List<Playlist> searchPlaylists(String keyword) {
        if (isBlank(keyword)) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return Collections.emptyList();
        }
        return playlistRepository.searchByName(keyword.trim());
    }

    @Override
    public List<Playlist> getActivePlaylistsByUser(int userId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return Collections.emptyList();
        }
        return playlistRepository.findAllActiveByUserId(userId);
    }

    @Override
    public List<Playlist> getArchivedPlaylistsByUser(int userId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return Collections.emptyList();
        }
        return playlistRepository.findAllArchivedByUserId(userId);
    }

    @Override
    public Playlist getPlaylistByIdAndUser(int id, int userId) {
        if (hasInvalidId(id) || userId <= 0) {
            if (userId <= 0) {
                System.out.println("Validation Error: User ID must be greater than 0.");
            }
            return null;
        }
        return playlistRepository.findByIdAndUserId(id, userId);
    }

    @Override
    public List<Playlist> searchPlaylistsByUser(String keyword, int userId) {
        if (isBlank(keyword)) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return Collections.emptyList();
        }
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return Collections.emptyList();
        }
        return playlistRepository.searchByNameAndUserId(keyword.trim(), userId);
    }

    @Override
    public List<Song> getSongsInPlaylist(int playlistId) {
        if (hasInvalidId(playlistId)) {
            return Collections.emptyList();
        }
        return playlistRepository.findSongsByPlaylistId(playlistId);
    }

    @Override
    public boolean addSongToPlaylist(int playlistId, int songId) {
        if (hasInvalidId(playlistId)) {
            return false;
        }
        if (songId <= 0) {
            System.out.println("Validation Error: Song ID must be greater than 0.");
            return false;
        }
        if (playlistRepository.findById(playlistId) == null) {
            System.out.println("Validation Error: Playlist ID " + playlistId + " was not found.");
            return false;
        }
        if (songRepository != null && songRepository.findById(songId) == null) {
            System.out.println("Validation Error: Song ID " + songId + " was not found.");
            return false;
        }
        return playlistRepository.addSongToPlaylist(playlistId, songId);
    }

    @Override
    public boolean removeSongFromPlaylist(int playlistId, int songId) {
        if (hasInvalidId(playlistId)) {
            return false;
        }
        if (songId <= 0) {
            System.out.println("Validation Error: Song ID must be greater than 0.");
            return false;
        }
        return playlistRepository.removeSongFromPlaylist(playlistId, songId);
    }

    private boolean hasValidPlaylistInput(String name, int userId) {
        if (isBlank(name)) {
            System.out.println("Validation Error: Playlist name cannot be blank.");
            return false;
        }
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        if (userRepository != null && userRepository.findById(userId) == null) {
            System.out.println("Validation Error: User ID " + userId + " was not found.");
            return false;
        }
        return true;
    }

    private boolean hasInvalidId(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Playlist ID must be greater than 0.");
            return true;
        }
        return false;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
