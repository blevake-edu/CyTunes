package com.coms309.roundtrip.trendingsongs;


import com.coms309.roundtrip.songs.Songs;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import java.time.LocalDate;


@Entity
public class TrendingSongs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "trending_id")
    @Schema(description = "Unique ID of the trending entry", example = "1")
    private Long trendingId;

    @ManyToOne
    @JoinColumn(name = "song_id", nullable = false)
    @Schema(description = "Song that is trending")
    private Songs song;

//    @Column(name = "trend_period", nullable = false)
//    @Schema(description = "The period of the trend (weekly, monthly)", example = "WEEKLY")
//    private String trendPeriod;

    @Enumerated(EnumType.STRING)
    @Column(name = "trend_period", nullable = false)
    private TrendPeriod trendPeriod;

    // might break from leap years, daylight saving transitions, etc
    @Column(name = "start_date")
    @Schema(description = "The starting date of the trend period", example = "2024-01-01")
    private LocalDate startDate;

    @Column(name = "end_date")
    @Schema(description = "The ending date of the trend period", example = "2024-01-07")
    private LocalDate endDate;

    @Column(name = "listen_count", nullable = false)
    @Schema(description = "Total listens during the trend period", example = "150")
    private Long listenCount;

    public TrendingSongs(Long trendingId, Songs song, TrendPeriod trendPeriod, LocalDate startDate, LocalDate endDate, Long listenCount) {
        this.trendingId = trendingId;
        this.song = song;
        this.trendPeriod = trendPeriod;
        this.startDate = startDate;
        this.endDate = endDate;
        this.listenCount = listenCount;
    }

    public TrendPeriod getTrendPeriod() {
        return trendPeriod;
    }

    public void setTrendPeriod(TrendPeriod trendPeriod) {
        this.trendPeriod = trendPeriod;
    }

    public TrendingSongs() {

    }

    public Long getTrendingId() {
        return trendingId;
    }

    public void setTrendingId(Long trendingId) {
        this.trendingId = trendingId;
    }

    public Songs getSong() {
        return song;
    }

    public void setSong(Songs song) {
        this.song = song;
    }



    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Long getListenCount() {
        return listenCount;
    }

    public void setListenCount(Long listenCount) {
        this.listenCount = listenCount;
    }
}
