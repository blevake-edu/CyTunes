package com.coms309.roundtrip.songs;

import com.coms309.roundtrip.albums.Albums;
import com.coms309.roundtrip.playlists.Playlists;
import com.coms309.roundtrip.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Might delete later "JpaSpecificationExecutor<Songs>"
@Repository
public interface SongRepo extends JpaRepository<Songs, Long>, JpaSpecificationExecutor<Songs> {


    Songs findByTitleAndArtistId(String title, User artistId);
    List<Songs> findByAlbumId(Albums albumId);
    List<Songs> findByArtistId(User artistId);

    @Query("SELECT DISTINCT s.genre From Songs s")
    List<String> findAllGenres();
}
