package com.coms309.roundtrip.playlists;

import com.coms309.roundtrip.user.User;
import com.coms309.roundtrip.user.UserRepo;
import com.coms309.roundtrip.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class PlaylistService {

    @Autowired
    private PlaylistRepo playlistRepo;

    @Autowired
    private UserService userService;

    public List<Playlists> getAllPlaylists(){
        return playlistRepo.findAll();
    }

    public void addPlaylist(Playlists playlist){
        playlistRepo.save(playlist);
    }

    public Optional<Playlists> getPlaylistByNameAndOwner(String name, User owner) {
        return playlistRepo.findByNameAndOwner(name, owner);
    }


    public Playlists getPlaylist(Long id){

        Optional<Playlists> playlistOptional = playlistRepo.findById(id);
        if (playlistOptional.isPresent()) {
            Playlists playlist = playlistOptional.get();
            return playlist;
        } else {
            return null;
        }

    }

    public void deletePlaylist(Long id){
        playlistRepo.deleteById(id);
    }

    public void addSharedPlaylist(Long playlistId, Long userId){

        User user = userService.getUser(userId);
        Playlists playlist = getPlaylist(playlistId);

        if (playlist.getShared()) {
            user.addPlaylist(playlist);
            userService.addUser(user);
        }
    }

    public void removeSharedPlaylist(Long playlistId) {
        Playlists playlist = getPlaylist(playlistId);
        Set<User> users = playlist.getUsers();

        for (User user : users) {
            user.getPlaylists().remove(playlist);
            userService.addUser(user);
        }
    }


    public void updateSharedStatus(Long playlistId, Long userId, boolean shared){
        Playlists playlist = getPlaylist(playlistId);
        playlist.setShared(shared);
        addPlaylist(playlist);
        if (shared) {
            addSharedPlaylist(playlistId, userId);
        } else {
            removeSharedPlaylist(playlistId);
        }
    }

    public List<Playlists> getAllSharedPlaylists() {
        return playlistRepo.findBySharedTrue();
    }

}
