package com.coms309.roundtrip.songs;

import com.coms309.roundtrip.albums.Albums;
import com.coms309.roundtrip.playlists.Playlists;
import com.coms309.roundtrip.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class SongService {

    @Autowired
    private SongRepo songRepo;

    public List<Songs> getAllSongs() {

        return songRepo.findAll();
    }



    public void addSong(Songs song) {

        songRepo.save(song);
    }

    // Little unsure if the "User artistId" is working correctly
    public Songs getSongByTitleAndArtist(String title, User artistId) {
        return songRepo.findByTitleAndArtistId(title, artistId);
    }

    public Songs getSong(Long id) {

        Optional<Songs> songOptional = songRepo.findById(id);
        if (songOptional.isPresent()) {
            Songs song = songOptional.get();
            return song;
        } else {
            return null;
        }

    }

    public void deleteSong(Long id) {
        songRepo.deleteById(id);
    }


    public List<Songs> getSongsByAlbumId(Albums albumId) {

        Optional<List<Songs>> songsOptional = Optional.ofNullable(songRepo.findByAlbumId(albumId));
        if (songsOptional.isPresent()) {
            List<Songs> listsongs = songsOptional.get();
            return listsongs;
        } else {
            return null;
        }

    }

    public List<Songs> getSongsByUser(User user) {
        Optional<List<Songs>> songsOptional = Optional.ofNullable(songRepo.findByArtistId(user));
        if (songsOptional.isPresent()){
            List<Songs> listsongs = songsOptional.get();
            return listsongs;
        } else {
            return null;
        }
    }

    public List<Songs> searchSongs(String title, String album, String artist, String genre, Integer year, Integer month, Integer day, LocalDate releaseDate) {
        return songRepo.findAll(SongSpecifications.withFilters(title, album, artist, genre, year, month, day, releaseDate));
    }

    public List<String> findAllGenres(){
        return songRepo.findAllGenres();
    }


}
