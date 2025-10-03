package com.example.cytunes;


import android.app.AlertDialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONObject;

import java.util.List;

/**
 * ListAdapter pattern for ListViews in the CreatorDashboardActivity.
 *
 * @author Jordan Rios
 */
public class ListAdapter extends ArrayAdapter<ListItemObject> {

    /**
     * Virtual Machine URL for connecting to backend endpoints
     */
    private String URL = "http://coms-3090-011.class.las.iastate.edu:8080";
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
    public ListAdapter(Context context, List<ListItemObject> items) {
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
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item, parent, false);
        }

        // Lookup view for data population
        TextView itemName = convertView.findViewById(R.id.itemName);
        TextView itemGenre = convertView.findViewById(R.id.songGenre);
        TextView itemID = convertView.findViewById(R.id.itemID);

        // Edit and Delete Buttons
        ImageButton editItemNameButton = convertView.findViewById(R.id.editItemNameButton);
        ImageButton deleteItemButton = convertView.findViewById(R.id.deleteItemButton);

        // Set OnClick methods
        editItemNameButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showNameChangeDialog(item);
            }
        });

        deleteItemButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDeleteConfirmationDialog(item);
            }
        });

        // Populate the data into the template view using the data object
        itemName.setText(item.getSongName());
        itemGenre.setText(item.getSongGenre());
        itemID.setText(item.getItemId());

        // Return the completed view to render on screen
        return convertView;
    }

    /**
     * Button method to change the title of the object (either song or album)
     * @param itemID
     * The item's ID, used in PUT request to find the intended item
     * @param newTitle
     * The string of the new title to replace the current item's title
     * @param itemType
     * The item's Type (either song or album), used to determine which endpoint to call
     */
    private void changeItemTitle(String itemID, String newTitle, ListItemObject.MediaType itemType){
        String putURL = URL;
        if (itemType == ListItemObject.MediaType.SONG) {
            putURL += "/songs/";
        } else {
            putURL += "/albums/";
        }
        JSONObject params = new JSONObject();
        try {
            params.put("title", newTitle);
        }catch(Exception e){
            e.printStackTrace();
        }


        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.PUT,
                putURL + itemID,
                params,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        if (currentContext instanceof CreatorDashboardActivity) {
                            ((CreatorDashboardActivity) currentContext).recreate();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());

                    }
                }
        );
        VolleySingleton.getInstance(currentContext).addToRequestQueue(jsonObjReq);
    }


    /**
     * Button method to DELETE an item (either song or album)
     * @param itemID
     * The item's ID, used in DELETE request to find the intended item
     * @param itemType
     * The item's Type (either song or album), used to determine which endpoint to call
     */
    private void makeDeleteItemRequest(String itemID, ListItemObject.MediaType itemType){
        String deleteURL = URL;
        if (itemType == ListItemObject.MediaType.SONG) {
            deleteURL += "/songs/";
        } else {
            deleteURL += "/albums/";
        }
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.DELETE,
                deleteURL + itemID,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        if (currentContext instanceof CreatorDashboardActivity) {
                            ((CreatorDashboardActivity) currentContext).recreate();
                        }

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley error", error.toString());
                    }
                }
        );

        VolleySingleton.getInstance(currentContext).addToRequestQueue(jsonObjReq);
    }

    // Method to show a confirmation dialog

    /**
     * CONFIRMATION WINDOW FOR DELETING A SONG OR ALBUM
     * @param itemToDelete
     * The ListItemObject that was selected to be deleted
     */
    private void showDeleteConfirmationDialog(ListItemObject itemToDelete) {
        //Grab items name and ID
        String itemName = itemToDelete.getSongName();
        String itemID = itemToDelete.getItemId();
        ListItemObject.MediaType itemType = itemToDelete.getItemType();

        new AlertDialog.Builder(currentContext)
                .setTitle("Delete Confirmation")
                .setMessage("Are you sure you want to delete " + itemName + "?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Code to execute when the user confirms deletion
                    makeDeleteItemRequest(itemID, itemType);
                    Toast.makeText(currentContext, itemName + " deleted.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", (dialog, which) -> {
                    // Code to execute when the user cancels
                    dialog.dismiss();
                })
                .show();
    }

    /**
     * Input window to change the name of the selected item (either song or album)
     * @param itemToNameChange
     * The ListItemObject that was selected to have it's title (name) changed
     */
    private void showNameChangeDialog(ListItemObject itemToNameChange) {
        String itemID = itemToNameChange.getItemId();
        String currentItemName = itemToNameChange.getSongName();
        ListItemObject.MediaType itemType = itemToNameChange.getItemType();

        // Create an EditText for user input
        EditText input = new EditText(currentContext);
        input.setHint("Enter new name");

        // Build the AlertDialog
        new AlertDialog.Builder(currentContext)
                .setTitle("Change Name")
                .setMessage("Enter the new name for this item: " + currentItemName)
                .setView(input) // Add the EditText to the dialog
                .setPositiveButton("OK", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        // Handle the name change (update it where needed)
                        changeItemTitle(itemID, newName, itemType);
                        Toast.makeText(currentContext, "Name changed to " + newName, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(currentContext, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

}

