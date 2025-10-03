package com.example.cytunes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class PlaylistPageActivity extends BaseActivity {

    private String URL = "http://coms-3090-011.class.las.iastate.edu:8080";

    private String playlistID;

    private TextView playlistTitle;

    private ListView songList;

    private ArtistListAdapter playlistAdapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playlist_page);

        this.homeNavButton = findViewById(R.id.home_btn);
        this.searchNavButton = findViewById(R.id.search_btn);
        this.libraryNavButton = findViewById(R.id.userLibrary_btn);


        this.homeNavButton.setOnClickListener(v -> navigateTo(HomeActivity.class));
        this.searchNavButton.setOnClickListener(v -> navigateTo(SearchSongsActivity.class));
        this.libraryNavButton.setOnClickListener(v -> navigateTo(UserLibraryActivity.class));

        //GET INTENT THAT STARTED THIS ACTIVITY, HOUSES PLAYLIST ID
        Intent currentIntent = getIntent();

        playlistID = currentIntent.getStringExtra("KEY_PLAYLISTID");

        playlistTitle = findViewById(R.id.playlist_header_title);
        setPlaylistHeaderName(playlistID);

        songList = findViewById(R.id.playlist_songlist);
        playlistAdapter = new ArtistListAdapter(this, new ArrayList<>());
        songList.setAdapter(playlistAdapter);

        listPlaylistSongs(playlistID);

        //Create on item clicked method for sending playlist to music player
        songList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                sendPlaylistToPlayer(playlistAdapter.getItem(i).getItemId(),i);
            }
        });

    }

    private void setPlaylistHeaderName(String playlist_id) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL + "/playlists/" + playlist_id,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try {

                            playlistTitle.setText(response.getJSONObject("playlist").getString("name"));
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

    private void listPlaylistSongs(String playlist_id) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL + "/playlistsongs/playlist/" + playlist_id,
                null, // Pass null as the request body since it's a GET request
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("VOLLEY RESPONSE SONGS", response.toString());

                        try {
                            JSONArray responseObj = response.getJSONArray("playlist");

                            // Parse the JSON array and add data to the adapter
                            for (int i = 0; i < responseObj.length(); i++) {
                                try {
                                    JSONObject jsonObject = responseObj.getJSONObject(i);
                                    Log.d("CURRENT SONG", jsonObject.toString());
                                    String songName = jsonObject.getString("title");
                                    String songGenre = jsonObject.getString("genre");
                                    String songId = jsonObject.getString("songId");

                                    // Create a ListItemObject and add it to the adapter
                                    ListItemObject item = new ListItemObject(songName, songGenre, songId);
                                    playlistAdapter.add(item);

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

    private void sendPlaylistToPlayer(String songID, int songPosition) {
        //Create Intent
        Intent intent = new Intent(PlaylistPageActivity.this, MusicPlayerActivity.class);
        //Add Extra for Song ID
        intent.putExtra("KEY_SONGID", songID);
        //Add Extra For Playlist ID
        intent.putExtra("KEY_PLAYLISTID", playlistID);
        //Add Extra For Song position in playlist
        intent.putExtra("KEY_POSITION", songPosition);

        startActivity(intent);
    }


}