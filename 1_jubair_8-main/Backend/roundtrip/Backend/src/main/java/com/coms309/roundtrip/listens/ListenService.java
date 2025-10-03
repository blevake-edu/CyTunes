package com.coms309.roundtrip.listens;

import com.coms309.roundtrip.songs.SongRepo;
import com.coms309.roundtrip.songs.Songs;
import com.coms309.roundtrip.user.User;
import com.coms309.roundtrip.user.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ListenService {
    @Autowired
    private ListenRepo listenRepository;

    @Autowired
    private UserRepo userRepository;

    @Autowired
    private SongRepo songRepository;

    public List<SongListenCount> getSongListenCountByArtist(Long artistId) {
        return listenRepository.findSongListenCountByArtistId(artistId);
    }

    public List<UserSongListenCount> getUserSongListenCount(Long userId) {
        return listenRepository.findUserSongListenCount(userId);
    }

    public Long getUserSongListens(Long userId, Long songId) {
        return listenRepository.countUserSongListens(userId, songId);
    }

    public void addListen(Long userId, Long songId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Songs song = songRepository.findById(songId).orElseThrow(() -> new RuntimeException("Song not found"));
        Listens listen = new Listens(user, song);
        listenRepository.save(listen);
    }

    public LocalDateTime getListenDateById(Long listenId) {
        Listens listen = listenRepository.findById(listenId).orElse(null);
        return listen != null ? listen.getListenDate() : null;
    }

    public List<Long> getListenIdsByUserId(Long userId) {
        return listenRepository.findAllByUserId(userId)
                .stream()
                .map(Listens::getListenId)
                .collect(Collectors.toList());
    }



}