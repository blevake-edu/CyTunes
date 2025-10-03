package com.coms309.roundtrip.listens;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ListenRepo extends JpaRepository<Listens, Long> {

    @Query("SELECT new com.coms309.roundtrip.listens.SongListenCount(s.songId, COUNT(l)) " +
            "FROM Listens l JOIN l.song s WHERE s.artistId.id = :artistId GROUP BY s.songId")
    List<SongListenCount> findSongListenCountByArtistId(@Param("artistId") Long id);

    @Query("SELECT new com.coms309.roundtrip.listens.UserSongListenCount(u.id, s.songId, COUNT(l)) " +
            "FROM Listens l JOIN l.user u JOIN l.song s WHERE u.id= :userId GROUP BY u.id, s.songId")
    List<UserSongListenCount> findUserSongListenCount(@Param("userId") Long userId);

    @Query("SELECT COUNT(l) FROM Listens l WHERE l.user.id = :userId AND l.song.songId = :songId")
    Long countUserSongListens(@Param("userId") Long userId, @Param("songId") Long songId);

    Optional<Listens> findById(Long listenId);

    List<Listens> findAllByUserId(Long userId);


//    @Query("SELECT l.song, COUNT(l.listenId) AS listenCount " +
//            "FROM Listens l " +
//            "WHERE l.listenDate BETWEEN :startDate AND :endDate " +
//            "GROUP BY l.song " +
//            "ORDER BY listenCount DESC")
//    List<Object[]> findTrendingSongs(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

        @Query("SELECT l.song, COUNT(l) " +
                "FROM Listens l " +
                "WHERE l.listenDate BETWEEN :startDate AND :endDate " +
                "GROUP BY l.song " +
                "ORDER BY COUNT(l) DESC")
        List<Object[]> findTrendingSongs(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);



}