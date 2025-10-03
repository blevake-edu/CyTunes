package com.coms309.roundtrip.likes;

import com.coms309.roundtrip.albums.Albums;
import com.coms309.roundtrip.likes.Likes;
import com.coms309.roundtrip.songs.Songs;
import com.coms309.roundtrip.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LikeRepo extends JpaRepository<Likes, Long> {

    /**
     *
     * @param user_id
     * @param song_id
     * @return
     */
    Optional<Likes> findByUserIdAndSongId(User user_id, Songs song_id);


    // Method to find likes by user for songs by a specific artist
     @Query("SELECT l FROM Likes l WHERE l.userId = :user AND l.songId.artistId = :artist")
     List<Likes> findByUserAndArtist(User user, User artist);

    List<Likes> findByUserId(User user);
}
