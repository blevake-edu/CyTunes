package com.coms309.roundtrip.following;

import com.coms309.roundtrip.likes.Likes;
import com.coms309.roundtrip.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FollowingService {

    @Autowired
    private FollowingRepo followingRepo;

    public Following getFollow(Long id){
        Optional<Following> followOptional = followingRepo.findById(id);
        if (followOptional.isPresent()) {
            Following follow = followOptional.get();
            return follow;
        } else {
            return null;
        }
    }

    public List<User> getFollowers(Long userId) {
        return followingRepo.findFollowersByUserId(userId);
    }

    public List<Long> getFollowerIds(Long userId) {
        return followingRepo.findFollowerIdsByUserId(userId);
    }

    public List<Long> getFollowingIds(Long userId) {
        return followingRepo.findFollowingIdsByUserId(userId);
    }

    public List<User> getFollowing(Long userId) {
        return followingRepo.findFollowingByUserId(userId);
    }


    public void addFollow(Following following) {
        followingRepo.save(following);
    }

    public void deleteFollow(Long id){
        followingRepo.deleteById(id);
    }

    //test comment

}
