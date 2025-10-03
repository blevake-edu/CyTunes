package com.example.cytunes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom adapter class to set the formatting of a Comment
 * @author Allison Arnold
 */
public class CommentsAdapter extends RecyclerView.Adapter<CommentsAdapter.CommentViewHolder> {
    private List<Comment> comments = new ArrayList<>();

    /**
     * Constructor needed to manage views of the Comments.
     * @param parent The ViewGroup into which the new View will be added after it is bound to
     *               an adapter position.
     * @param viewType The view type of the new View.
     *
     * @return new CommentViewHolder
     */
    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.comment_item, parent, false);
        return new CommentViewHolder(view);
    }

    /**
     * Additional constructor needed to manage views of the Comments.
     * @param holder The ViewHolder which should be updated to represent the contents of the
     *        item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        Comment comment = comments.get(position);
        holder.username.setText(comment.getUsername());
        holder.commentText.setText(comment.getCommentText());
        holder.timestamp.setText(comment.getTimestamp());
        // Set emoji if applicable
    }

    /**
     * Getter that returns the size/length of the total comments list
     * @return comments.size
     */
    @Override
    public int getItemCount() {
        return comments.size();
    }

    /**
     * Adds the Comment parameter to the comments list and updates the size
     * @param comment
     */
    public void addComment(Comment comment) {
        comments.add(comment);
        notifyItemInserted(comments.size() - 1);
    }

    /**
     * Static class to help manage the views of the Comments
     */
    public static class CommentViewHolder extends RecyclerView.ViewHolder {
        TextView username, commentText, timestamp;
        // Other views like emoji can be added here

        /**
         * Additional constructor to help manage views of the Comments
         * @param itemView
         */
        public CommentViewHolder(View itemView) {
            super(itemView);
            username = itemView.findViewById(R.id.username);
            commentText = itemView.findViewById(R.id.commentText);
            timestamp = itemView.findViewById(R.id.timestamp);
        }
    }
}