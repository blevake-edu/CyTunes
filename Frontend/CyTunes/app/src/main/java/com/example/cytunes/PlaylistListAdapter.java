package com.example.cytunes;


import android.content.Context;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import android.widget.TextView;

import java.util.List;

public class PlaylistListAdapter extends ArrayAdapter<PlaylistItemObject> {
    /**
     * The Activity context in which this Adapter instance is being used
     */
    private Context currentContext;

    public PlaylistListAdapter(Context context, List<PlaylistItemObject> items) {
        super(context, 0, items);
        this.currentContext = context;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Get the data item for this position
        PlaylistItemObject item = getItem(position);

        // Check if an existing view is being reused, otherwise inflate the view
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.playlist_list_item, parent, false);
        }

        // Lookup view for data population
        TextView itemName = convertView.findViewById(R.id.playlistItemName);

        // Populate the data into the template view using the data object
        itemName.setText(item.getPlaylistName());


        // Return the completed view to render on screen
        return convertView;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        // Get the data item for this position
        PlaylistItemObject item = getItem(position);

        // Check if an existing view is being reused, otherwise inflate the view
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.playlist_list_item, parent, false);
        }

        // Lookup view for data population
        TextView itemName = convertView.findViewById(R.id.playlistItemName);

        // Populate the data into the template view using the data object
        itemName.setText(item.getPlaylistName());


        // Return the completed view to render on screen
        return convertView;
    }

}
