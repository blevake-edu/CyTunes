package com.example.cytunes;

import android.app.AlertDialog;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONObject;

import java.io.IOException;

/**
 * This websocket activity is for multiple users to listen to the same song simultaneously.
 *
 * @author Jordan Rios
 */
public class ListenSessionActivity extends BaseActivity {

    private MediaPlayer mediaPlayer;
    private ListenSessionWebSocketClient webSocketClient;
    private ImageButton playButton, pauseButton;
    private SeekBar seekBar;
    private boolean isSeeking = false;
    private final static String URL = "http://coms-3090-011.class.las.iastate.edu:8080/songs/";
    private TextView textStatus, sessionSongPlaying;
    private String currentSongID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listen_session);

//        Intent intent = getIntent();
//        currentSongID = intent.getStringExtra("KEY_SONGID");

        /*
        HARDCODED FOR DEMO PURPOSES ONLY
        -currentSongID is used for the media player
        -The commented out code above is for when the user selects a song to create a session
        similar to how the music player knows what song to load.
         */
        currentSongID = "21";


        textStatus = findViewById(R.id.textStatus);
        sessionSongPlaying = findViewById(R.id.sessionSong);
        mediaPlayer = new MediaPlayer();

        playButton = findViewById(R.id.sessionPlayButton);
        pauseButton = findViewById(R.id.sessionPauseButton);
        showJoinSessionDialog();
        seekBar = findViewById(R.id.seekBar);


        mediaPlayer.setOnCompletionListener(mp -> textStatus.setText("Playback completed"));
        mediaPlayer.setOnSeekCompleteListener(mp -> isSeeking = false);


        playButton.setOnClickListener(v -> {
            mediaPlayer.start();
            Log.d("MEDIA PLAYER ACTION", "PLAY BUTTON CLICKED; SENDING PLAY EVENT");
            webSocketClient.sendPlayEvent();
        });

        pauseButton.setOnClickListener(v -> {
            mediaPlayer.pause();
            Log.d("MEDIA PLAYER ACTION", "PAUSE BUTTON CLICKED; SENDING PAUSE EVENT");
            webSocketClient.sendPauseEvent();
        });

        seekBar.setMax(mediaPlayer.getDuration());
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && !isSeeking) {
                    isSeeking = true;
                    mediaPlayer.seekTo(progress);
                    webSocketClient.sendSeekEvent(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Update SeekBar progress
        new Thread(() -> {
            while (mediaPlayer != null) {
                if (!isSeeking && mediaPlayer.isPlaying()) {
                    seekBar.setProgress(mediaPlayer.getCurrentPosition());
                }
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private void showJoinSessionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Join a Session");

        // Set up the input field
        final EditText input = new EditText(this);
        input.setHint("Enter Session ID");
        builder.setView(input);

        // Set up the buttons
        builder.setPositiveButton("Join", (dialog, which) -> {
            String sessionId = input.getText().toString().trim();
            if (sessionId.isEmpty()) {
                Toast.makeText(this, "Session ID cannot be empty", Toast.LENGTH_SHORT).show();
                showJoinSessionDialog(); // Re-show the dialog if input is empty
            } else {
                initializeWebSocket(sessionId);
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.cancel();
            finish(); // Close the activity if the user cancels
        });

        builder.show();
    }

    private void initializeWebSocket(String sessionId) {
        loadSong(currentSongID);
        displaySongData(currentSongID);

        seekBar.setEnabled(true);

        // Initialize the WebSocket client
        webSocketClient = new ListenSessionWebSocketClient(mediaPlayer, sessionId);
        textStatus.setText("Connected to session: " + sessionId);

        // Enable playback controls
        playButton.setEnabled(true);
        pauseButton.setEnabled(true);
        seekBar.setEnabled(true);
    }

    private void loadSong(String songId){
        String mp3URL = URL + songId + "/data";
        try {
            mediaPlayer.setDataSource(mp3URL);
//            mediaPlayer.setOnPreparedListener(mp -> {
//                //start playback or update UI here if needed
//                playButton.setEnabled(true);
//            });
            mediaPlayer.prepareAsync();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void displaySongData(String songId) {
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
                            String artistUsername = " by " + artistObj.getString("username");
                            String titleAndName = songName + artistUsername;
                            sessionSongPlaying.setText(titleAndName);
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
}
