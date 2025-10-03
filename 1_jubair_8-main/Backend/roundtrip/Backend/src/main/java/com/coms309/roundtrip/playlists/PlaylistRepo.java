package com.coms309.roundtrip.playlists;

import com.coms309.roundtrip.albums.Albums;
import com.coms309.roundtrip.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlaylistRepo extends JpaRepository<Playlists, Long> {

    /**
     * Method to find an album by its title and the creator
     * @param name
     * @param owner
     * @return
     */
    Optional<Playlists> findByNameAndOwner(String name, User owner);

    /**
     * 
     * @return
     */
    List<Playlists> findBySharedTrue();
}
