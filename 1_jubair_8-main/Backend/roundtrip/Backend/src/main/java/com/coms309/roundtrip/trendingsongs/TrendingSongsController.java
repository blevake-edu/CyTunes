package com.coms309.roundtrip.trendingsongs;

import com.coms309.roundtrip.songs.Songs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trending")
public class TrendingSongsController {
    @Autowired
    private TrendingSongsService trendingSongsService;

    @Autowired
    private TrendingSongsRepo trendingSongsRepo;

    @GetMapping("/{timePeriod}")
    public List<TrendingSongs> getTrendingSongs(@PathVariable String timePeriod) {
        try {
            TrendPeriod trendPeriod = TrendPeriod.valueOf(timePeriod.toUpperCase());
            return trendingSongsRepo.findTrendingSongs(trendPeriod);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid time period. Supported: WEEKLY, MONTHLY, FIVE, ALL_TIME");
        }
    }

    @PostMapping("/calculate/{timePeriod}")
    public ResponseEntity<String> calculateTrending(@PathVariable String timePeriod) {
        try {
            TrendPeriod trendPeriod = TrendPeriod.valueOf(timePeriod.toUpperCase());
            trendingSongsService.calculateTrendingSongs(trendPeriod);
            return new ResponseEntity<>("Trending songs calculated", HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Invalid time period. Supported: WEEKLY, MONTHLY", HttpStatus.BAD_REQUEST);
        }
    }

    // -------------------------

    @PostMapping("/artist/{artistId}")
    public ResponseEntity<String> calculateAllTimeTrendingForArtist(@PathVariable Long artistId) {
        try {
            trendingSongsService.calculateAllTimeTrendingSongsForArtist(artistId);
            return ResponseEntity.ok("All-time trending songs calculated successfully for artist ID: " + artistId);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error calculating all-time trending songs: " + e.getMessage());
        }
    }

    @GetMapping("/{artistId}/top-trending-songs")
    public ResponseEntity<List<Object[]>> getTopTrendingSongsForArtist(@PathVariable Long artistId) {
        List<Object[]> topSongs = trendingSongsService.getTop5SongsForArtist(artistId);
        return ResponseEntity.ok(topSongs);
    }

}

