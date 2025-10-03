package com.coms309.roundtrip.comments;

import com.coms309.roundtrip.songs.Songs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepo extends JpaRepository<Comments, Long> {
    // Find comments by songId
    List<Comments> findBySongId(Songs songId);

    // Find comments by parentCommentId (for replies)
    List<Comments> findByParentComment(Comments parentComment);
}
