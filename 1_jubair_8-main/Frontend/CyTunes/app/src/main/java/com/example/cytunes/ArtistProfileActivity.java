package com.example.cytunes;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * This view houses all of an artists songs and albums. This view is public to users and
 * is accessible through the search screen. Selecting an item in the song or album list
 * will take the user to the music player or album page, respectively.
 * @author Jordan Rios
 */
public class ArtistProfileActivity extends AppCompatActivity {
    /**
     * The user profile for the current artist
     */
    private ImageView artistProfileImage;
    /**
     * The username for the current artist
     */
    private TextView artistUsername;
    /**
     * ListViews housing the list of songs or albums
     */
    private ListView songsRecyclerView, albumsRecyclerView;

    private Button follow, unfollow;

    private int itemToUnfollow;

    /**
     * Used to GET artist id to populate artist information
     */
    private String artistID;
    /**
     * Virtual Machine URL for connecting to backend endpoints
     */
    private String URL = "http://coms-3090-011.class.las.iastate.edu:8080";

    /**
     * List Adapter for songs
     */
    private ArtistListAdapter songAdapter;
    /**
     * List Adapter for albums
     */
    private ArtistListAdapter albumAdapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_artist_profile);

        //GET INTENT THAT STARTED THIS ACTIVITY, HOUSES ARTIST ID
        Intent currentIntent = getIntent();

        artistID = currentIntent.getStringExtra("KEY_ARTISTID");

        // Initialize Views
        artistProfileImage = findViewById(R.id.artistProfileImage);
        artistUsername = findViewById(R.id.artistUsername);
        songsRecyclerView = findViewById(R.id.songsRecyclerView);
        albumsRecyclerView = findViewById(R.id.albumsRecyclerView);
        follow = findViewById(R.id.followButton);
        unfollow = findViewById(R.id.unfollowButton);

        setArtistUsername(artistID);

        // Initialize and set up Songs RecyclerView

        // Initialize the adapter with an empty list (data will be added later)
        songAdapter = new ArtistListAdapter(this, new ArrayList<>());
        songsRecyclerView.setAdapter(songAdapter);
        //add data
        listCreatorSongs();

        //Clicking on a song item sends user to music player to play song
        songsRecyclerView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                String songID = songAdapter.getItem(i).getItemId();
                sendSongToPlayer(songID);
            }
        });

        // Initialize the adapter with an empty list (data will be added later)
        albumAdapter = new ArtistListAdapter(this, new ArrayList<>());
        albumsRecyclerView.setAdapter(albumAdapter);
        //add data
        listCreatorAlbums();

        //Clicking on an album item sends user to album page to list songs in the album
        albumsRecyclerView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                int albumID = Integer.parseInt(albumAdapter.getItem(i).getItemId());
                sendToAlbumPage(albumID);
            }
        });

        follow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                followUser(artistID, User.getUserId());
            }
        });

        getIDsofAllUserIsFollowing();
        unfollow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                unfollow();
            }
        });

    }

    /**
     * Sets up the page to display artist information based on artists userID
     * @param user_id
     * Artists userID
     */
    private void setArtistUsername(String user_id) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL + "/users/" + user_id,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try {
                            artistUsername.setText(response.getJSONObject("user").getString("username"));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                    }
                })
        { };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }

    /**
     * GET Request to list all songs from the artist the page is for.
     * Then creates list item objects that are then used by the List Adapter
     */
    private void listCreatorSongs() {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL + "/artist/" + artistID + "/songs",
                null, // Pass null as the request body since it's a GET request
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("VOLLEY RESPONSE SONGS", response.toString());

                        try {
                            JSONArray responseObj = response.getJSONArray("song");

                            // Parse the JSON array and add data to the adapter
                            for (int i = 0; i < responseObj.length(); i++) {
                                try {
                                    JSONObject jsonObject = responseObj.getJSONObject(i);
                                    Log.d("CURRENT SONG", jsonObject.getString("title"));
                                    String songName = jsonObject.getString("title");
                                    String songGenre = jsonObject.getString("genre");
                                    String songId = jsonObject.getString("songId");

                                    // Create a ListItemObject and add it to the adapter
                                    ListItemObject item = new ListItemObject(songName, songGenre, songId);
                                    songAdapter.add(item);

                                } catch (JSONException e) {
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

    /**
     * GET Request to list all albums from the artist the page is for.
     * Creates list item objects that are then used by the List Adapter
     */
    private void listCreatorAlbums() {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL + "/artist/" + artistID + "/albums",
                null, // Pass null as the request body since it's a GET request
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("VOLLEY RESPONSE ALBUMS", response.toString());

                        try {
                            JSONArray responseObj = response.getJSONArray("albums:");
                            Log.d("JSON ALBUM ARRAY", responseObj.toString());

                            // Parse the JSON array and add data to the adapter
                            for (int i = 0; i < responseObj.length(); i++) {
                                try {
                                    JSONObject jsonObject = responseObj.getJSONObject(i);
                                    Log.d("CURRENT ALBUM", jsonObject.getString("title"));
                                    String albumName = jsonObject.getString("title");
                                    String albumId = jsonObject.getString("albumId");

                                    // Create a ListItemObject and add it to the adapter
                                    ListItemObject item = new ListItemObject(albumName, albumId);
                                    albumAdapter.add(item);

                                } catch (JSONException e) {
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

    /**
     * Sends user to the music player to load the song using songID
     * @param songId
     * The songs ID, used to find correct song to play
     */
    private void sendSongToPlayer(String songId){
        Intent intent = new Intent(ArtistProfileActivity.this, MusicPlayerActivity.class);
        intent.putExtra("KEY_SONGID", songId);
        startActivity(intent);
    }

    /**
     * Sends user to the album page using albumID
     * @param albumID
     * The albums ID, used to find the correct album
     */
    private void sendToAlbumPage(int albumID) {
        Intent intent = new Intent(ArtistProfileActivity.this, AlbumActivity.class);
        intent.putExtra("KEY_ALBUMID", albumID);
        startActivity(intent);
    }

    private void followUser(String artistId, String userId){
        JSONObject postData = new JSONObject();
        try{
            postData.put("followerId", userId);
            postData.put("followingId", artistId);
        }catch (JSONException e){
            e.printStackTrace();
        }

        JsonObjectRequest jsonObj = new JsonObjectRequest(
                (Request.Method.POST),
                URL + "/follow",
                postData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Toast.makeText(getApplicationContext(), "artist followed", Toast.LENGTH_SHORT).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("volley error", error.toString());
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObj);
    }

    //delete a follow with its id
    private void unfollow(){
        JsonObjectRequest jsonObj = new JsonObjectRequest(
                Request.Method.DELETE,
                URL + "/follow/" + itemToUnfollow,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Toast.makeText(getApplicationContext(), "artist unfollowed", Toast.LENGTH_SHORT).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("volley error", error.toString());
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObj);
    }

    private void getIDsofAllUserIsFollowing(){
        JsonArrayRequest jsonObj = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/following/ids/" + User.getUserId(),
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        System.out.println("ids of all following items for this user: " + response);
                        try {
                            itemToUnfollow = response.getInt(0); //always grabs...what?
                            itemToUnfollow = 10;
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("volley error", error.toString());
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObj);
    }

}
