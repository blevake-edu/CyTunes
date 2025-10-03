package com.coms309.roundtrip.albums;

import com.coms309.roundtrip.songs.Songs;
import com.coms309.roundtrip.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class AlbumService {

    @Autowired
    private AlbumRepo albumRepo;

    public List<Albums> getAllAlbums(){

        return albumRepo.findAll();
    }

    public void addAlbum(Albums album){

        albumRepo.save(album);
    }

    // Little unsure if the "User artistId" is working correctly
    public Optional<Albums> getAlbumByTitleAndCreator(String title, User creator) {
        return albumRepo.findByTitleAndCreator(title, creator);
    }


    public Albums getAlbum(Long id){

        Optional<Albums> albumOptional = albumRepo.findById(id);
        if (albumOptional.isPresent()) {
            Albums album = albumOptional.get();
            return album;
        } else {
            return null;
        }

    }

    public void deleteAlbum(Long id){
        albumRepo.deleteById(id);
    }

    public List<Albums> getAlbumsByCreator(User creator){
        Optional<List<Albums>> albumsOptional = Optional.ofNullable(albumRepo.findByCreator(creator));
        if (albumsOptional.isPresent()){
            List<Albums> listalbums = albumsOptional.get();
            return listalbums;
        } else {
            return null;
        }
    }

}
