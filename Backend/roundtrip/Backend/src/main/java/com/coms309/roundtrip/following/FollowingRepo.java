package com.coms309.roundtrip.following;

import com.coms309.roundtrip.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FollowingRepo extends JpaRepository<Following, Long> {

    @Query("SELECT f.follower FROM Following f WHERE f.following.id = :id")
    List<User> findFollowersByUserId(@Param("id") Long userId);

    @Query("SELECT f.id FROM Following f WHERE f.following.id = :id")
    List<Long> findFollowerIdsByUserId(@Param("id") Long userId);

    @Query("SELECT f.following FROM Following f WHERE f.follower.id = :id")
    List<User> findFollowingByUserId(@Param("id") Long userId);

    @Query("SELECT f.id FROM Following f WHERE f.follower.id = :id")
    List<Long> findFollowingIdsByUserId(@Param("id") Long userId);


}
