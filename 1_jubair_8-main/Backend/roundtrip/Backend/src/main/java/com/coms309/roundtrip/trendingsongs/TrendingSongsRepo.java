package com.coms309.roundtrip.trendingsongs;

import com.coms309.roundtrip.songs.Songs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TrendingSongsRepo extends JpaRepository<TrendingSongs, Long> {

        @Query("SELECT ts FROM TrendingSongs ts WHERE ts.trendPeriod = :trendPeriod ORDER BY ts.listenCount DESC")
        List<TrendingSongs> findTrendingSongs(@Param("trendPeriod") TrendPeriod trendPeriod);

        @Modifying
        @Query("DELETE FROM TrendingSongs ts WHERE ts.trendPeriod = :trendPeriod")
        void bulkDeleteByTimePeriod(@Param("trendPeriod") TrendPeriod trendPeriod);

        @Modifying
        @Query("DELETE FROM TrendingSongs ts " +
                "WHERE ts.song.artistId.id = :artistId")
        void bulkDeleteByArtist(@Param("artistId") Long artistId);


        @Query("SELECT s, COUNT(l) " +
                "FROM Songs s " +
                "JOIN Listens l ON s.songId = l.song.songId " +
                "WHERE s.artistId.id = :artistId " +
                "GROUP BY s.songId " +
                "ORDER BY COUNT(l) DESC")
        List<Object[]> findAllTimeTrendingSongsByArtist(@Param("artistId") Long artistId);


        @Query("SELECT ts.song, SUM(ts.listenCount) as totalListenCount " +
                "FROM TrendingSongs ts " +
                "WHERE ts.song.artistId.id = :artistId " +
                "GROUP BY ts.song " +
                "ORDER BY totalListenCount DESC")
        Page<Object[]> findTopTrendingSongsByArtist(@Param("artistId") Long artistId, Pageable pageable);


}