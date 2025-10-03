package com.coms309.roundtrip.likes;

import com.coms309.roundtrip.likes.LikeRepo;
import com.coms309.roundtrip.likes.Likes;
import com.coms309.roundtrip.songs.Songs;
import com.coms309.roundtrip.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LikeService {

    @Autowired
    private LikeRepo likeRepo;

    public List<Likes> getAllLikes(){
        return likeRepo.findAll();
    }

    public void addLike(Likes like){
        likeRepo.save(like);
    }

    public Optional<Likes> getLikeByUserIdAndSongId(User user_id, Songs song_id) {
        return likeRepo.findByUserIdAndSongId(user_id, song_id);
    }


    public Likes getLike(Long id){

        Optional<Likes> likeOptional = likeRepo.findById(id);
        if (likeOptional.isPresent()) {
            Likes like = likeOptional.get();
            return like;
        } else {
            return null;
        }

    }

    public void deleteLike(Long id){
        likeRepo.deleteById(id);
    }

     public List<Likes> getLikesByUserAndArtist(User user, User artist) {
        return likeRepo.findByUserAndArtist(user, artist); }

    public List<Likes> getLikesByUser(User user) {
        return likeRepo.findByUserId(user);
    }
}
