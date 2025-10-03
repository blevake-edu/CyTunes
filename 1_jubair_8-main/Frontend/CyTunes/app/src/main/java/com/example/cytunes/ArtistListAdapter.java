package com.example.cytunes;


import android.app.AlertDialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONObject;

import java.util.List;

/**
 * List Adapter to help populate and provide functionality ListView items.
 * @author Jordan Rios
 */
public class ArtistListAdapter extends ArrayAdapter<ListItemObject> {

    /**
     * The Activity context in which this Adapter instance is being used
     */
    private Context currentContext;

    /**
     * Constructor for the ListAdapter class
     * @param context
     * The activity context in which this Adapter instance is being used
     * @param items
     * The list of ListItemObjects that this Adapter is created for
     */
    public ArtistListAdapter(Context context, List<ListItemObject> items) {
        super(context, 0, items);
        this.currentContext = context;
    }

    /**
     * Get a View that displays the data at the specified position in the data set.
     * You can either create a View manually or inflate it from an XML layout file.
     * @param position
     * The position of the item within the adapter's data set of the item whose view we want.
     * @param convertView
     * The view to be used for populating data
     * @param parent
     * The container for which the list is contained
     * @return
     * Returns the view with data displayed
     */
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Get the data item for this position
        ListItemObject item = getItem(position);

        // Check if an existing view is being reused, otherwise inflate the view
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.artist_profile_list_item, parent, false);
        }

        // Lookup view for data population
        TextView itemName = convertView.findViewById(R.id.artistItemName);
        TextView itemGenre = convertView.findViewById(R.id.artistSongGenre);




        // Populate the data into the template view using the data object
        itemName.setText(item.getSongName());
        itemGenre.setText(item.getSongGenre());

        // Return the completed view to render on screen
        return convertView;
    }

}

