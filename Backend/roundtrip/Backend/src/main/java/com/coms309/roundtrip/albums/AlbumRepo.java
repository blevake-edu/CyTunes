package com.coms309.roundtrip.albums;

import com.coms309.roundtrip.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlbumRepo extends JpaRepository<Albums, Long> {

    /**
     * Method to find an album by its title and the creator
     * @param title
     * @param creator
     * @return
     */
    Optional<Albums> findByTitleAndCreator(String title, User creator);

    List<Albums> findByCreator(User creator);

}