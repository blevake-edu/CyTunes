package com.example.cytunes;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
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

import java.io.IOException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

/**
 * Activity that displays a MP3 Player and song information. User can
 * play, pause, or skip a song. User can also make comments.
 * @author Allison Arnold
 */
public class MusicPlayerActivity extends BaseActivity {

    /**
     * MediaPlayer that manages the actual playback of a song.
     */
    MediaPlayer mediaPlayer;

    /**
     * Buttons that let a user interact with the current song.
     */
    ImageButton skipButton, playButton, pauseButton;

    /**
     * SeekBar that shows the progress of the song.
     */
    SeekBar seekBar;

    /**
     * TextViews that show the current time of the song, the total time
     * of the song, data about the song playing, a field to enter the
     * user's username, and a field to enter the user's comment.
     */
    TextView songPlaying, commentBox, txt_End, txt_Start, userNameBox;

    /**
     * Button that sends the user's typed comment to be processed.
     */
    Button sendMessage;

    /**
     * Scrollable view that displays all the Comments made on a song.
     */
    RecyclerView commentsRecyclerView;

    /**
     * Custom adapter that manages Comments.
     */
    CommentsAdapter commentsAdapter;

    /**
     * ArrayList containing all the Comments made on the song.
     */
    List<Comment> commentList = new ArrayList<>();

    /**
     * URL to access the server, specifically songs.
     */
    private final static String URL = "http://coms-3090-011.class.las.iastate.edu:8080/songs/";

    /**
     * URL to access the server.
     */
    private final static String PLAINURL = "http://coms-3090-011.class.las.iastate.edu:8080/";

    /**
     * Websocket URL, specifically for comments.
     */
    private final static String WSURL = "ws://coms-3090-011.class.las.iastate.edu:8080/ws/comments/";

    /**
     * Handler that helps manage the threads (main thread and the song playing).
     */
    private Handler mHandler;

    /**
     * Runnable that helps update the SeekBar as the song plays.
     */
    private Runnable mUpdateSeekbar;

    /**
     * WebSocketClient that manages the interactions between Comments and the
     * websocket.
     */
    private CommentWebSocketClient webSocketClient;

    /**
     * Gives broader access to user ID to facilitate smoother comment interactions.
     */
    private String gotUserID;

    /**
     * id of the song currently playing
     */
    private String currentSongID;

    /**
     * Array list containing all songIDs in selected playlist
     */
    private ArrayList<String> ListOfSongs = new ArrayList<String>();

    //position in the playlist
    private int playlistPosition;

    /**
     * Dropdown for adding songs to playlist
     */
    private Spinner playlistSpinner;

    /**
     * ArrayAdapter for playlist spinner
     */
    private PlaylistListAdapter playlistAdapter;

    private boolean addToPlaylistSelected = false;

    /**
     * Required onCreate method. Assignments, sets up song to be played,
     * sets up Comment websocket
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_music_player);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_player), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        /* Include the bottom navigation buttons */
        this.homeNavButton = findViewById(R.id.home_btn);
        this.searchNavButton = findViewById(R.id.search_btn);
        this.libraryNavButton = findViewById(R.id.userLibrary_btn);

        this.homeNavButton.setOnClickListener(v -> navigateTo(HomeActivity.class));
        this.searchNavButton.setOnClickListener(v -> navigateTo(SearchSongsActivity.class));
        this.libraryNavButton.setOnClickListener(v -> navigateTo(UserLibraryActivity.class));

        /* Assignments */
        skipButton = findViewById(R.id.skipButton);
        playButton = findViewById(R.id.playButton);
        pauseButton = findViewById(R.id.pauseButton);
        seekBar = findViewById(R.id.seekBar);
        songPlaying = findViewById(R.id.songPlaying);
        commentBox = findViewById(R.id.commentBox);
        sendMessage = findViewById(R.id.sendButton);
        commentsRecyclerView = findViewById(R.id.commentsRecyclerView);
        txt_End = findViewById(R.id.txtEnd);
        txt_Start = findViewById(R.id.txtStart);
        userNameBox = findViewById(R.id.userNameBox);
        userNameBox.setText(User.getCurrentUserName());

        commentsAdapter = new CommentsAdapter();
        commentsRecyclerView.setAdapter(commentsAdapter);
        commentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        Handler mainHandler = new Handler(Looper.getMainLooper());


        playButton.setEnabled(false);

        /* When you click on a song title in the search, it'll get that
            song's id and send it here
         */
        Intent intent = getIntent();
        if (intent.hasExtra("KEY_PLAYLISTID")) {
            //fill ListOfSongs with song ids from playlist
            Log.d("From Playlist", "ID: " + intent.getStringExtra("KEY_PLAYLISTID"));
            Log.d("From Playlist", "POS: " + intent.getIntExtra("KEY_POSITION", 0));

            String playlistID = intent.getStringExtra("KEY_PLAYLISTID");
            playlistPosition = intent.getIntExtra("KEY_POSITION", 0);
            currentSongID = intent.getStringExtra("KEY_SONGID");

            addSongsFromPlaylist(playlistID);

        } else {
            currentSongID = intent.getStringExtra("KEY_SONGID");
        }

        Log.d("SONGLIST EMPTY?", String.valueOf(ListOfSongs.isEmpty()));

        int convertedSongID = Integer.parseInt(currentSongID);
        loadSong(convertedSongID);
        displaySongData(convertedSongID);

        //POPULATE PLAYLIST LIST
        playlistSpinner = findViewById(R.id.musicPlayer_addToPlaylist);
        playlistAdapter = new PlaylistListAdapter(this, new ArrayList<PlaylistItemObject>());

        playlistSpinner.setAdapter(playlistAdapter);

        playlistSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (addToPlaylistSelected) {
                    Log.d("ADD TO PLAYLIST CALLED", "PL NAME: " + playlistAdapter.getItem(i).getPlaylistName() + " | PL ID: " + playlistAdapter.getItem(i).getPlaylistId() + " | SONG ID: " + currentSongID);

                    String playlistToAddTo = playlistAdapter.getItem(i).getPlaylistId();

                    JSONObject postData = new JSONObject();


                    try {
                        postData.put("songId", Long.parseLong(currentSongID));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    addSongToPlaylist(playlistToAddTo, postData);
                }
                else {
                    Log.d("SPINNER", "AUTO SELECT CALL PREVENTED!");
                    addToPlaylistSelected = true;
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
                Log.d("NOTHING SELECTED", "Okay cool");
            }
        });

        listUserPlaylists();

        /* Websocket setup stuff for comments */
        try {
            MusicPlayerActivity activity = this;
            URI uri = new URI(WSURL + convertedSongID);
            webSocketClient = new CommentWebSocketClient(uri, mainHandler, activity);
            webSocketClient.connect();
        }catch (URISyntaxException e){
            e.printStackTrace();
        }

        /* Sends websocket message */
        sendMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String commentText = commentBox.getText().toString();
                try {
                    String userNamePass = userNameBox.getText().toString();
                    sendComment(commentText, convertedSongID, userNamePass);
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        /* Handle seekbar progress */
        mHandler = new Handler();
        mUpdateSeekbar = new Runnable() {
            @Override
            public void run() {
                if(mediaPlayer != null){
                    int currentPosition = mediaPlayer.getCurrentPosition();
                    int totalDuration = mediaPlayer.getDuration();
                    seekBar.setProgress(currentPosition * 100 / totalDuration);
                    mHandler.postDelayed(this, 1000);

                    //THIS CAUSES INFINITE LOOP
//                    if (currentPosition == totalDuration) {
//                        Log.d("SONG ALERT", "SONG DONE");
//                        goToNextSong(intent);
//                    }
                }
            }
        };

        /* Lets SeekBar be draggable */
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if(fromUser){
                    int newPosition = mediaPlayer.getDuration() * progress / 100;
                    mediaPlayer.seekTo(newPosition);
                }

            }

            /* Pause the audio when user starts seeking */
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                if(mediaPlayer.isPlaying()){
                    mediaPlayer.pause();
                }

            }

            /* Resume audio playback when user stops seeking */
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                mediaPlayer.start();
            }
        });

        /* Continually updates the text view to show the current time of the song */
        final Handler handler= new Handler();
        final int Delay =1000;
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                String currentTime = createTime(mediaPlayer.getCurrentPosition());
                txt_Start.setText(currentTime);
                handler.postDelayed(this,Delay);
            }
        },Delay);

        /* Pressing the play button starts the song */
        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(mediaPlayer != null && mediaPlayer.isPlaying() == false){
                    mediaPlayer.start();
                    mHandler.postDelayed(mUpdateSeekbar, 1000);
                }
            }
        });

        /* Pressing the pause button pauses the song */
        pauseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mediaPlayer.pause();
                mHandler.removeCallbacks(mUpdateSeekbar);
            }
        });

        skipButton.setOnClickListener(v -> goToNextSong(intent));
    }

    /* Release the MediaPlayer resources when the activity is destroyed
        and wrap up the websocket */
    @Override
    protected void onDestroy(){
        super.onDestroy();
        if(mediaPlayer != null){
            mediaPlayer.release();
            mediaPlayer = null;
            mHandler.removeCallbacks(mUpdateSeekbar);
        }

        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.close();
        }
    }

    /**
     * Using the passed songID to access MP3 data, the function sets up
     * the MediaPlayer to play the song.
     * @param songId
     */
    private void loadSong(int songId){
        String mp3URL = URL + songId + "/data";
        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(mp3URL);
            mediaPlayer.setOnPreparedListener(mp -> {
                //start playback or update UI here if needed
                playButton.setEnabled(true);
                String endTime = createTime(mediaPlayer.getDuration());
                txt_End.setText(endTime);
            });
            mediaPlayer.prepareAsync();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Calculates the current time of the song.
     * @param duration
     * @return time
     */
    public String createTime(int duration) {
        String time ="";
        int min = duration/1000/60;
        int sec = duration/1000%60;
        time+=min+":";
        if(sec<10)
        {
            time+="0";
        }
        time+=sec;
        return time;
    }

    /**
     * Uses a GET request from the songID to get song data (title,
     * artist name) to set a text view
     * @param songId
     */
    private void displaySongData(int songId) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL + songId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try{
                            JSONObject songObj = response.getJSONObject("song");
                            String songName = songObj.getString("title");
                            JSONObject artistObj = songObj.getJSONObject("artistId");
                            String artistFirstName = artistObj.getString("firstname");
                            String artistLastName = artistObj.getString("lastname");
                            String artistFullName = " by " + artistFirstName + " " + artistLastName;
                            String titleAndName = songName + artistFullName;
                            songPlaying.setText(titleAndName);
                        }catch(Exception e){
                            e.printStackTrace();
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

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }

    /**
     * Used during commenting. Takes the user's username they enter to
     * get their user ID.
     * @param userName
     */
    private void getIdFromUserName (String userName) {
        //use username to get userID /users/username/<username>
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                PLAINURL + "users/username/" + userName,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try{
                            JSONObject userObj = response.getJSONObject("user");
                            gotUserID = userObj.getString("id"); //string?
                        }catch(Exception e){
                            e.printStackTrace();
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

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }

    /**
     * Takes all relevant comment data, puts into a JSON object, then sends to the
     * websocket.
     * @param commentText what the user typed into the comment text field
     * @param songID so the websocket knows which song to post the comment to
     * @param userName
     * @throws JSONException
     */
    private void sendComment(String commentText, int songID, String userName) throws JSONException {

        getIdFromUserName(userName); //updates gotUserName

            //then websocket stuff starts here
        if (webSocketClient != null && webSocketClient.isOpen()) {
            // Construct a JSON message (adjust based on backend expectations)
            JSONObject comment = new JSONObject();
            comment.put("commentText", commentText);
            comment.put("userId", User.getUserId()); // Replace with actual user ID, gotUserID
            comment.put("songId", songID);
            //can also emoji and parent comment id

            // Send the message through the WebSocket
            webSocketClient.send(comment.toString());
        }
    }

    /**
     * Function that interacts with the comment adapter, comment list, and
     * comment recycler view to update and post all current comments.
     * @param comment
     */
    public void addCommentToChat(Comment comment) {

        //commentsAdapter.addComment(new Comment("username", "This is a comment", "emoji","timestamp"));
        commentsAdapter.addComment(comment); //adding this does post the previous comments

        commentList.add(comment);
        commentsAdapter.notifyItemInserted(commentList.size() - 1);
        commentsRecyclerView.setAdapter(commentsAdapter); //i guess this does nothing
    }

    private void listUserPlaylists() {
        JsonArrayRequest jsonObjReq = new JsonArrayRequest(
                Request.Method.GET,
                PLAINURL + "playlists",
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
                                        playlistAdapter.add(item);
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

    private void addSongToPlaylist(String playlistId, JSONObject jsonRequest) {
        JsonObjectRequest addToPlaylistRequest = new JsonObjectRequest(Request.Method.POST, PLAINURL + "playlistsongs/playlist/" + playlistId, jsonRequest,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("V Playlist Response", response.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("V Playlist Error", error.toString());
                    }
                }
                ) {
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(addToPlaylistRequest);
    }

    private void addSongsFromPlaylist(String playlist_id) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                PLAINURL + "playlistsongs/playlist/" + playlist_id,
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
                                    Log.d("ADDING TO LIST", jsonObject.toString());

                                    //Extract songID
                                    String songId = jsonObject.getString("songId");

                                    //Add song ID to ListOfSongs
                                    ListOfSongs.add(songId);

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

    private void goToNextSong(Intent startingIntent) {
        if(startingIntent.hasExtra("KEY_PLAYLISTID") && playlistPosition + 1 < ListOfSongs.size()){
            Intent nextSong = new Intent(MusicPlayerActivity.this, MusicPlayerActivity.class);
            //Add Extra for next Song ID
            nextSong.putExtra("KEY_SONGID", ListOfSongs.get(playlistPosition + 1));
            //Add Extra for playlist ID
            nextSong.putExtra("KEY_PLAYLISTID", startingIntent.getStringExtra("KEY_PLAYLISTID"));
            //Add Extra for next Position
            nextSong.putExtra("KEY_POSITION", playlistPosition + 1);

            startActivity(nextSong);
        }
        else {
            Intent replaySong = new Intent(MusicPlayerActivity.this, MusicPlayerActivity.class);
            replaySong.putExtra("KEY_SONGID", currentSongID);
            startActivity(replaySong);
        }
    }

}