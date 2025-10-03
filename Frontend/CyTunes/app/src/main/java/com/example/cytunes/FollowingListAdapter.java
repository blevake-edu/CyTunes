package com.example.cytunes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class FollowingListAdapter extends ArrayAdapter<ListItemObjectForFollow>  {

    private Context currentContext;

    public FollowingListAdapter(Context context, List<ListItemObjectForFollow> items) {
        super(context, 0, items);
        this.currentContext = context;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Get the data item for this position
        ListItemObjectForFollow item = getItem(position); //HERE

        // Check if an existing view is being reused, otherwise inflate the view
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.following_list_item, parent, false);
        }

        // Lookup view for data population
        TextView artistName = convertView.findViewById(R.id.artistNameItem);
        //TextView itemGenre = convertView.findViewById(R.id.unfollowButton);

        // Populate the data into the template view using the data object
        artistName.setText(item.getArtistNameForFollow()); //HERE
        //itemGenre.setText(item.getSongGenre());

        // Return the completed view to render on screen
        return convertView;
    }
}
