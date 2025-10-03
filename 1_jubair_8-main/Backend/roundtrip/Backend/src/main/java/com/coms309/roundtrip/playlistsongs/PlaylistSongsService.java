package com.coms309.roundtrip.playlistsongs;

import com.coms309.roundtrip.playlists.Playlists;
import com.coms309.roundtrip.songs.Songs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PlaylistSongsService {

    @Autowired
    private PlaylistSongsRepo psongRepo;

    public List<PlaylistSongs> getSongsByPlaylist(Playlists playlistId){
        return psongRepo.findByPlaylist(playlistId);
    }

    public List<PlaylistSongs> getPlaylistsBySong(Songs songId){
        return psongRepo.findBySong(songId);
    }
    public PlaylistSongs addSongToPlaylist(PlaylistSongs playlistSong){
        return psongRepo.save(playlistSong);
    }

    public boolean removeSongFromPlaylist(Playlists playlistId, Songs songId){
        PlaylistSongsKey id = new PlaylistSongsKey();
        id.setPlaylistId(playlistId.getPlaylistId());
        id.setSongId(songId.getSongId());
        Optional<PlaylistSongs> playlistSongsOptional = psongRepo.findById(id);
        if (playlistSongsOptional.isPresent()) {
            psongRepo.deleteById(id);
            return true;
        }
        return false;
    }

    public Optional<PlaylistSongs> findByPlaylistIdAndSongId(Long playlistId, Long songId) {
        return psongRepo.findByIdPlaylistIdAndIdSongId(playlistId, songId);
    }
}
