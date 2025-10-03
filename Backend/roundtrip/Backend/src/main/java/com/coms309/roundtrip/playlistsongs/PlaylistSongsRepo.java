package com.coms309.roundtrip.playlistsongs;

import com.coms309.roundtrip.playlists.Playlists;
import com.coms309.roundtrip.songs.Songs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlaylistSongsRepo extends JpaRepository<PlaylistSongs, PlaylistSongsKey> {
    List<PlaylistSongs> findByPlaylist(Playlists playlist);
    List<PlaylistSongs> findBySong(Songs song);
    Optional<PlaylistSongs> findByIdPlaylistIdAndIdSongId(Long playlistId, Long songId);
}
