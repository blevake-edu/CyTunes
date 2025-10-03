package com.example.cytunes;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class UserLibraryActivity extends BaseActivity {

    private ListView userPlaylists;

    private PlaylistListAdapter userPlaylistAdapter;

    private String URL = "http://coms-3090-011.class.las.iastate.edu:8080";

    private ImageButton createPlaylistButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_library);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.userLibrary), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        this.homeNavButton = findViewById(R.id.home_btn);
        this.searchNavButton = findViewById(R.id.search_btn);
        this.libraryNavButton = findViewById(R.id.userLibrary_btn);


        this.homeNavButton.setOnClickListener(v -> navigateTo(HomeActivity.class));
        this.searchNavButton.setOnClickListener(v -> navigateTo(SearchSongsActivity.class));
        this.libraryNavButton.setOnClickListener(v -> navigateTo(UserLibraryActivity.class));

        createPlaylistButton = findViewById(R.id.library_createPlaylist_btn);

        //START OF PLAYLIST STUFF
        userPlaylists = findViewById(R.id.library_userPlaylists);
        userPlaylistAdapter = new PlaylistListAdapter(this, new ArrayList<PlaylistItemObject>());

        userPlaylists.setAdapter(userPlaylistAdapter);

        listUserPlaylists();

        userPlaylists.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                String playlistID = userPlaylistAdapter.getItem(i).getPlaylistId();
                sendToPlaylistPage(playlistID);
            }
        });

        createPlaylistButton.setOnClickListener(v -> showPlaylistDialog());

    }

    private void listUserPlaylists() {
        JsonArrayRequest jsonObjReq = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/playlists",
                null, // Pass null as the request body since it's a GET request
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("VOLLEY RESPONSE SONGS", response.toString());

                        try {
                            //JSONArray responseObj = response.getJSONArray("playlist");
                            for(int i = 0; i < response.length(); i++) {
                                try {
                                    JSONObject jsonObject = response.getJSONObject(i);
                                    String playlistOwnerID = jsonObject.getJSONObject("owner").getString("id");
                                    if (playlistOwnerID.equals(User.getUserId())) {
                                        Log.d("PLAYLIST ID AND NAME", jsonObject.getString("playlistId") + " " + jsonObject.getString("name"));
                                        String playlistName = jsonObject.getString("name");
                                        String playlistID = jsonObject.getString("playlistId");
                                        PlaylistItemObject item = new PlaylistItemObject(playlistName, playlistID);
                                        userPlaylistAdapter.add(item);
                                    }
                                } catch (JSONException e){
                                    e.printStackTrace();
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                    }
                });

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);

    }

    private void showPlaylistDialog() {
        // Create an EditText for user input
        EditText input = new EditText(this);
        input.setHint("Enter playlist name");

        // Build the AlertDialog
        new AlertDialog.Builder(this)
                .setTitle("Create New Playlist")
                .setMessage("Enter the name for this Playlist!")
                .setView(input) // Add the EditText to the dialog
                .setPositiveButton("Create", (dialog, which) -> {
                    String playlistName = input.getText().toString().trim();
                    if (!playlistName.isEmpty()) {
                        // Call POST request
                        createPlaylist(playlistName);
                        Toast.makeText(getApplicationContext(), "Creating playlist named " + playlistName, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getApplicationContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void createPlaylist(String playlistName) {
        JSONObject playlistOwner = new JSONObject();
        try {
            playlistOwner.put("id", User.getUserId());
        } catch (Exception e) {
            e.printStackTrace();
        }

        JSONObject playlistPostData = new JSONObject();

        try {
            playlistPostData.put("name", playlistName);
            playlistPostData.put("owner", playlistOwner);
            playlistPostData.put("shared", false);
        } catch (Exception e) {
            e.printStackTrace();
        }

        JsonObjectRequest playlistObjRequest = new JsonObjectRequest(
                Request.Method.POST,
                URL + "/playlists",
                playlistPostData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Playlist Response", response.toString());
                        Toast.makeText(getApplicationContext(), "Playlist Created!", Toast.LENGTH_SHORT).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Playlist Error", error.toString());
                    }
                }
        ) {};

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(playlistObjRequest);

    }

    /**
     * Sends user to the playlist page using playlistID
     * @param playlistID
     * The playlists ID, used to find the correct playlist
     */
    private void sendToPlaylistPage(String playlistID) {
        Intent intent = new Intent(UserLibraryActivity.this, PlaylistPageActivity.class);
        intent.putExtra("KEY_PLAYLISTID", playlistID);
        startActivity(intent);
    }

}