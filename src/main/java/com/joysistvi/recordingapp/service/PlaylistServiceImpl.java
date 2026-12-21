package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.repository.PlaylistRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PlaylistServiceImpl implements PlaylistService {
    private final PlaylistRepository playlistRepository;

    public PlaylistServiceImpl(PlaylistRepository playlistRepository) {
        this.playlistRepository = playlistRepository;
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
    public boolean createPlaylist(String name, int userId) {
        if (!validName(name) || !validId(userId, "User")) return false;
        if (!playlistRepository.findByUserId(userId).isEmpty()) {
            System.out.println("Validation Error: This user already has a playlist.");
            return false;
        }
        return playlistRepository.save(new Playlist(name.trim(), userId));
    }

    @Override
    public boolean updatePlaylist(int id, String name, int userId) {
        if (!validId(id, "Playlist") || !validName(name) || !validId(userId, "User")) return false;
        if (playlistRepository.findByUserId(userId).stream().anyMatch(playlist -> playlist.getId() != id)) {
            System.out.println("Validation Error: This user already has a playlist.");
            return false;
        }
        return playlistRepository.update(new Playlist(id, name.trim(), userId, false));
    }

    @Override
    public boolean deletePlaylist(int id) {
        return validId(id, "Playlist") && playlistRepository.deleteById(id);
    }

    @Override
    public boolean archivePlaylist(int id) {
        return validId(id, "Playlist") && playlistRepository.archiveById(id);
    }

    @Override
    public boolean restorePlaylist(int id) {
        return validId(id, "Playlist") && playlistRepository.restoreById(id);
    }

    @Override
    public List<Playlist> searchPlaylists(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search term cannot be blank.");
            return new ArrayList<>();
        }
        return playlistRepository.searchByName(keyword.trim());
    }

    private boolean validName(String name) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Playlist name cannot be blank.");
            return false;
        }
        return true;
    }

    private boolean validId(int id, String label) {
        if (id <= 0) {
            System.out.println("Validation Error: " + label + " ID must be greater than 0.");
            return false;
        }
        return true;
    }


    // Use findByUserId
    @Override
    public List<Playlist> getPlaylistsByUser(int userId) {
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be positive.");
            return Collections.emptyList();
        }
        return playlistRepository.findByUserId(userId).stream()
                .filter(playlist -> !playlist.isArchived())
                .toList();
    }


    // Used findSongsByPlaylistId
    @Override
    public List<Song> getSongsInPlaylist(int playlistId) {
        if (playlistId <= 0) {
            System.out.println("Validation Error: Playlist ID must be positive.");
            return new ArrayList<>(); // to avoid NullPointerException
            // empty list
        }


        List<Song> results = playlistRepository.findSongsByPlaylistId(playlistId);
        if (results != null) {
            return results;
        } else {
            return new ArrayList<>();
        }
    }

    @Override
    public boolean addSongToPlaylist(int playlistId, int songId) {
        if (playlistId <= 0) {
            System.out.println("Validation Error: Playlist ID must be positive.");
            return false;
        }
        if (songId <= 0) {
            System.out.println("Validation Error: Song ID must be positive.");
            return false;
        }
        return playlistRepository.addSongToPlaylist(playlistId, songId);
    }

    @Override
    public boolean removeSongFromPlaylist(int playlistId, int songId) {
        if (playlistId <= 0) {
            System.out.println("Validation Error: Playlist ID must be positive.");
            return false;
        }
        if (songId <= 0) {
            System.out.println("Validation Error: Song ID must be positive.");
            return false;
        }
        return playlistRepository.removeSongsFromPlaylist(playlistId, songId);
    }
}
