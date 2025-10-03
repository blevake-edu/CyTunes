package com.coms309.roundtrip.trendingsongs;

import com.coms309.roundtrip.listens.ListenRepo;
import com.coms309.roundtrip.songs.Songs;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class TrendingSongsService {

    private static final Logger logger = LoggerFactory.getLogger(TrendingSongsService.class);


    @Autowired
    private ListenRepo listenRepo;

    @Autowired
    private TrendingSongsRepo trendingSongsRepo;

    @Transactional
    public void calculateTrendingSongs(TrendPeriod trendPeriod) {
        LocalDateTime now = LocalDateTime.now(); // Use LocalDateTime for date and time
        LocalDateTime startDateTime, endDateTime;

        if (trendPeriod == TrendPeriod.WEEKLY) {
            startDateTime = now.minusDays(7).with(LocalTime.MIN); // Start of the day 7 days ago
            endDateTime = now.with(LocalTime.MAX); // End of today
        } else if (trendPeriod == TrendPeriod.MONTHLY) {
            startDateTime = now.withDayOfMonth(1).with(LocalTime.MIN); // Start of the first day of the current month
            endDateTime = now.with(LocalTime.MAX); // End of today
        } else if (trendPeriod == TrendPeriod.FIVE) {
            startDateTime = now.minusMinutes(5); // Five minutes ago
            endDateTime = now; // Current time
        } else {
            throw new IllegalArgumentException("Unsupported time period");
        }

        // Log the date range for debugging
        logger.info("Calculating trending songs for {}: Start={}, End={}", trendPeriod, startDateTime, endDateTime);

        // Use the date range in the query
        List<Object[]> trendingData = listenRepo.findTrendingSongs(startDateTime, endDateTime);
        trendingSongsRepo.bulkDeleteByTimePeriod(trendPeriod); // Clear old data

        for (Object[] data : trendingData) {
            TrendingSongs trendingSong = new TrendingSongs();
            trendingSong.setSong((Songs) data[0]);
            trendingSong.setListenCount((Long) data[1]);
            trendingSong.setTrendPeriod(trendPeriod);
            trendingSong.setStartDate(startDateTime.toLocalDate());
            trendingSong.setEndDate(endDateTime.toLocalDate());

            trendingSongsRepo.save(trendingSong);
        }
    }

    @Transactional
    public void calculateAllTimeTrendingSongsForArtist(Long artistId) {
        // Fetch all-time trending songs for the artist
        List<Object[]> trendingData = trendingSongsRepo.findAllTimeTrendingSongsByArtist(artistId);

        // Clear existing trending songs for the artist
        trendingSongsRepo.bulkDeleteByArtist(artistId);

        // Save new all-time trending songs for the artist
        for (Object[] data : trendingData) {
            TrendingSongs trendingSong = new TrendingSongs();
            trendingSong.setSong((Songs) data[0]);
            trendingSong.setListenCount((Long) data[1]);
            trendingSong.setTrendPeriod(TrendPeriod.ALL_TIME); // This is fixed to ALL_TIME
            trendingSong.setStartDate(null); // No need for a start date in all-time
            trendingSong.setEndDate(null);   // No need for an end date in all-time

            trendingSongsRepo.save(trendingSong);
        }
    }

    // ----------------------------------


    @Scheduled(cron = "0 0 0 * * *") // Executes every day at midnight
    public void recalculateAllTimeTrendingSongs() {
        logger.info("Recalculating all-time trending songs...");
        List<Object[]> trendingData = listenRepo.findTrendingSongs(LocalDateTime.MIN, LocalDateTime.now());

        trendingSongsRepo.bulkDeleteByTimePeriod(TrendPeriod.ALL_TIME);

        for (Object[] data : trendingData) {
            TrendingSongs trendingSong = new TrendingSongs();
            trendingSong.setSong((Songs) data[0]);
            trendingSong.setListenCount((Long) data[1]);
            trendingSong.setTrendPeriod(TrendPeriod.ALL_TIME);
            trendingSongsRepo.save(trendingSong);
        }
    }


    public List<Object[]> getTop5SongsForArtist(Long artistId) {
        Pageable top5 = PageRequest.of(0, 5); // Fetch the first 5 results
        Page<Object[]> topTrendingSongs = trendingSongsRepo.findTopTrendingSongsByArtist(artistId, top5);
        return topTrendingSongs.getContent(); // Extract the content from the Page
    }



}
