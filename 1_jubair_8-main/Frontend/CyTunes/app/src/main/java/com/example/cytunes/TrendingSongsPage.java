package com.example.cytunes;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;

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

public class TrendingSongsPage extends BaseActivity {

    private String URL = "http://coms-3090-011.class.las.iastate.edu:8080";

    private ListView songList;

    private ArtistListAdapter trendlistAdapter;

    private Button weeklyButton, monthlyButton, alltimeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trending_songs_page);

        this.homeNavButton = findViewById(R.id.home_btn);
        this.searchNavButton = findViewById(R.id.search_btn);
        this.libraryNavButton = findViewById(R.id.userLibrary_btn);


        this.homeNavButton.setOnClickListener(v -> navigateTo(HomeActivity.class));
        this.searchNavButton.setOnClickListener(v -> navigateTo(SearchSongsActivity.class));
        this.libraryNavButton.setOnClickListener(v -> navigateTo(UserLibraryActivity.class));

        songList = findViewById(R.id.trend_song_list);
        trendlistAdapter = new ArtistListAdapter(this, new ArrayList<>());
        songList.setAdapter(trendlistAdapter);

        //Setup time period buttons
        weeklyButton = findViewById(R.id.trend_weekly_btn);
        monthlyButton = findViewById(R.id.trend_monthly_btn);
        alltimeButton = findViewById(R.id.trend_alltime_btn);

        listTrendingSongs("WEEKLY");

        weeklyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                trendlistAdapter.clear();
                listTrendingSongs("WEEKLY");
                weeklyButton.setTextColor(Color.parseColor("#ffffff"));
                monthlyButton.setTextColor(Color.parseColor("#171717"));
                alltimeButton.setTextColor(Color.parseColor("#171717"));
            }
        });

        monthlyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                trendlistAdapter.clear();
                listTrendingSongs("MONTHLY");
                weeklyButton.setTextColor(Color.parseColor("#171717"));
                monthlyButton.setTextColor(Color.parseColor("#ffffff"));
                alltimeButton.setTextColor(Color.parseColor("#171717"));
            }
        });

        alltimeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                trendlistAdapter.clear();
                listTrendingSongs("ALL_TIME");
                weeklyButton.setTextColor(Color.parseColor("#171717"));
                monthlyButton.setTextColor(Color.parseColor("#171717"));
                alltimeButton.setTextColor(Color.parseColor("#ffffff"));
            }
        });

        songList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                String songID = trendlistAdapter.getItem(i).getItemId();
                sendSongToPlayer(songID);
            }
        });
    }

    private void listTrendingSongs(String timePeriod) {
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/trending/" + timePeriod,
                null, // Pass null as the request body since it's a GET request
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("VOLLEY RESPONSE SONGS", response.toString());

                        try {


                            // Parse the JSON array and add data to the adapter
                            for (int i = 0; i < response.length(); i++) {
                                try {
                                    JSONObject currentSong = response.getJSONObject(i).getJSONObject("song");

                                    Log.d("CURRENT SONG", currentSong.toString());
                                    String songName = "#" + (i+1) + " " +currentSong.getString("title");
                                    String songGenre = currentSong.getString("genre");
                                    String songId = currentSong.getString("songId");

                                    // Create a ListItemObject and add it to the adapter
                                    ListItemObject item = new ListItemObject(songName, songGenre, songId);
                                    trendlistAdapter.add(item);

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

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrReq);
    }

    /**
     * Sends user to the music player to load the song using songID
     * @param songId
     * The songs ID, used to find correct song to play
     */
    private void sendSongToPlayer(String songId){
        Intent intent = new Intent(TrendingSongsPage.this, MusicPlayerActivity.class);
        intent.putExtra("KEY_SONGID", songId);
        startActivity(intent);
    }
}