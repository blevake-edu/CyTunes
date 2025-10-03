package com.example.cytunes;

import android.os.Bundle;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Multipart;

/**
 * The creator dashboard is where users with the "CREATOR" role can manage their
 * songs and albums. They can create new songs/albums and manage existing songs/albums.
 *
 * @author Jordan Rios
 */
public class CreatorDashboardActivity extends BaseActivity {
    //SONG VARS
    /**
     * the identifier for the selected song file
     */
    private Uri selectedFileUri;
    /**
     * text input fields for creating songs/albums
     */
    private EditText titleInput, genreInput, albumIdInput, albumNameInput;
    /**
     * buttons for making POST requests (song/album creation)
     */
    private Button createSongButton, createAlbumButton;
    //API
    /**
     * interface for creating multipart requests for song creation
     */
    private ApiService apiService;
    /**
     * static var for request code, used when selecting mp3 file
     */
    private static final int PICK_AUDIO_REQUEST = 1;
    /**
     * Volley request queue, soon to be replaced by Volley Singleton
     */
    private RequestQueue requestQueue;
    /**
     * Virtual Machine URL for connecting to backend endpoints
     */
    private String URL = "http://coms-3090-011.class.las.iastate.edu:8080";

    //List Views and Adapters
    /**
     * Adapter for populating list of creator songs and handles PUT and DELETE requests
     * for each song item.
     */
    private ListAdapter songAdapter;
    /**
     * The parent container for song list item objects
     */
    private ListView songListView;
    /**
     * Adapter for populating list of creator albums and handles PUT and DELETE requests
     * for each album item.
     */
    private ListAdapter albumAdapter;
    /**
     * The parent container for album list item objects
     */
    private ListView albumListView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_creator_dashboard);

        //BOTTOM NAVBAR BUTTON VIEWS
        this.homeNavButton = findViewById(R.id.home_btn);
        this.searchNavButton = findViewById(R.id.search_btn);
        this.libraryNavButton = findViewById(R.id.userLibrary_btn);

        //ONCLICK LISTENERS FOR NAVBAR BUTTONS
        this.homeNavButton.setOnClickListener(v -> navigateTo(HomeActivity.class));
        this.searchNavButton.setOnClickListener(v -> navigateTo(SearchSongsActivity.class));
        this.libraryNavButton.setOnClickListener(v -> navigateTo(UserLibraryActivity.class));


        //Load username
        TextView headerUsername = findViewById(R.id.usernameHeader);

        headerUsername.setText(User.getCurrentUserName());

        //Volley
        requestQueue = Volley.newRequestQueue(this);

        //START OF UPLOADING SONG/ALBUM ASSETS
        //Headers
        TextView albumHeader = findViewById(R.id.albumHeader);
        LinearLayout albumGroup = findViewById(R.id.createAlbumGroup);

        TextView songHeader = findViewById(R.id.songHeader);
        LinearLayout songGroup = findViewById(R.id.createSongGroup);

        //EXPAND/COLLAPSE song creation card
        songHeader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (songGroup.getVisibility() == View.GONE){
                    songGroup.setVisibility(View.VISIBLE);
                } else {
                    songGroup.setVisibility(View.GONE);
                }
            }
        });

        //EXPAND/COLLAPSE album creation card
        albumHeader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (albumGroup.getVisibility() == View.GONE){
                    albumGroup.setVisibility(View.VISIBLE);
                } else {
                    albumGroup.setVisibility(View.GONE);
                }
            }
        });


        //input fields
        titleInput = findViewById(R.id.titleInput);
        genreInput = findViewById(R.id.genreInput);
        albumIdInput = findViewById(R.id.albumIdInput);
        albumNameInput = findViewById(R.id.albumName);

        //buttons
        Button selectFileButton = findViewById(R.id.selectFileButton);
        createSongButton = findViewById(R.id.testPostAddButton);
        createAlbumButton = findViewById(R.id.createAlbumBtn);

        //List Viewer
        songListView = findViewById(R.id.songListView);
        albumListView = findViewById(R.id.albumListView);
        listCreatorSongs();
        listCreatorAlbums();

        // Initialize the adapter with an empty list (data will be added later)
        songAdapter = new ListAdapter(this, new ArrayList<>());
        songListView.setAdapter(songAdapter);

        albumAdapter = new ListAdapter(this, new ArrayList<>());
        albumListView.setAdapter(albumAdapter);

        // Initialize Retrofit
        OkHttpClient client = new OkHttpClient.Builder().build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(URL) // Your base  CHANGE THIS
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        //Click Listeners
        selectFileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openFileChooser();
            }
        });

        /* Adds Song Upon Click */
        createSongButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String title = titleInput.getText().toString();
                Long artistId = Long.parseLong(User.getUserId());
                String genre = genreInput.getText().toString();
                Long albumId = Long.parseLong(albumIdInput.getText().toString());
                Long.parseLong(albumIdInput.getText().toString());

                Log.d("MainActivity", "Captured Inputs -> Title: " + title + ", Artist ID: " + artistId + ", Genre: " + genre + ", Album ID: " + albumId);
                if (selectedFileUri != null) {
                    uploadSong(title, artistId, genre, albumId, selectedFileUri);
                } else {
                    Log.e("MainActivity", "No file selected");
                }
            }
        });

        // Adds album on click
        createAlbumButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                //Get album name and user id
                String albumName = albumNameInput.getText().toString();
                Long artistId = Long.parseLong(User.getUserId());
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
                String todayDate = dateFormat.format(new Date());

                JSONObject creator = new JSONObject();

                try {
                    creator.put("id", artistId);
                } catch (Exception e) {
                    e.printStackTrace();
                }


                JSONObject postData = new JSONObject();
                try {
                    postData.put("title", albumName);
                    postData.put("creator", creator);
                    postData.put("releaseDate", todayDate);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                makePostAlbumJsonObjReq(postData);
            }
        });

    }

    //Helper Methods for song Uploads
    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("audio/*"); // Specify the type of file to select
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Select Audio"), PICK_AUDIO_REQUEST);
    }

    // Override onActivityResult to handle the selected file
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_AUDIO_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedFileUri = data.getData(); // Save the selected file URI
            Log.d("MainActivity", "Selected file URI: " + selectedFileUri.toString());
        }
    }

    /**
     * Creates Request Body for POST song request
     * @param title
     * Title of the song to be added
     * @param artistId
     * User ID of the artist that the song belongs to
     * @param genre
     * Genre of the song to be added
     * @param albumId
     * ID of the album this song is to be included in
     * @param fileUri
     * URI of the song's mp3 file
     */
    private void uploadSong(String title, Long artistId, String genre, Long albumId, Uri fileUri) {

        byte[] fileData = getFileDataFromUri(fileUri);
        String fileName = getFileName(fileUri);
        if (fileData == null || fileData.length == 0) {
            Log.e("MainActivity", "File data is null or empty");
            Toast.makeText(this, "Failed to read file data", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create request body for the file
        RequestBody requestFile = RequestBody.create(fileData, MediaType.parse("audio/mpeg"));
        MultipartBody.Part body = MultipartBody.Part.createFormData("file", fileName, requestFile);

        // Create request bodies for other parameters
        RequestBody titlePart = RequestBody.create( title,MediaType.parse("text/plain"));
        RequestBody artistIdPart = RequestBody.create( String.valueOf(artistId), MediaType.parse("text/plain"));
        RequestBody genrePart = RequestBody.create( genre, MediaType.parse("text/plain"));
        // Get today's date
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String todayDate = dateFormat.format(new Date());

        RequestBody uploadDatePart = RequestBody.create( todayDate, MediaType.parse("text/plain"));
        RequestBody albumIdPart = RequestBody.create( String.valueOf(albumId), MediaType.parse("text/plain"));

        // Call the API
        Call<ResponseBody> call = apiService.uploadSong(body, titlePart, artistIdPart, genrePart, uploadDatePart, albumIdPart);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, retrofit2.Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Log.d("MainActivity", "Song posted successfully");
                    updateCreatorSongs();
                } else {
                    Log.e("MainActivity", "Failed to post song: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("MainActivity", "Error: " + t.getMessage());
            }
        });


    }

    /**
     * Gets the file name of a given Uniform Resource Identifier
     * @param uri
     * The URI of a given file
     * @return
     * Returns the file name
     */
    @SuppressLint("Range")
    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME));
                }
            } finally {
                cursor.close();
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }


    /**
     * Gets the file data (in this case the mp3) from a given Uniform
     * Resource Identifier in the form of a byte array
     * @param uri
     * The URI of a given file
     * @return
     * Returns file data in the form of a byte array
     */
    private byte[] getFileDataFromUri(Uri uri) {
        try (InputStream inputStream = getContentResolver().openInputStream(uri)) {
            if (inputStream != null) {
                ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
                int bufferSize = 1024;
                byte[] buffer = new byte[bufferSize];

                int len;
                while ((len = inputStream.read(buffer)) != -1) {
                    byteBuffer.write(buffer, 0, len);
                }
                return byteBuffer.toByteArray();
            }
        } catch (IOException e) {
            Log.e("MainActivity", "Error reading file data: " + e.getMessage());
        }
        return null;
    }

    /**
     * POST request for creating an album
     * @param jsonRequest
     * The JSON Body containing information about the album to be created
     */
    private void makePostAlbumJsonObjReq(JSONObject jsonRequest) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.POST,
                URL+"/albums",
                jsonRequest,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try {
                            Toast.makeText(getApplicationContext(), "Album " + jsonRequest.getString("title") + "Created!", Toast.LENGTH_LONG).show();
                            updateCreatorAlbums();
                            albumNameInput.setText("");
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
                }
        ) {
        };

        // Adding request to request queue
        requestQueue.add(jsonObjReq);
    }


    /**
     * GET Request to list all songs from the user currently logged in.
     * Then creates list item objects that are then used by the List Adapter
     */
    private void listCreatorSongs() {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL + "/artist/" + User.getUserId() + "/songs",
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

        requestQueue.add(jsonObjReq);
    }

    /**
     * Refreshes the song ListView when an item in the list changes,
     * an item is added, or an item is deleted
     */
    private void updateCreatorSongs() {
        songAdapter.clear();
        listCreatorSongs();
    }

    /**
     * GET Request to list all albums from the user currently logged in.
     * Then creates list item objects to be used by the List Adapter
     */
    private void listCreatorAlbums() {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL + "/artist/" + User.getUserId() + "/albums",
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

        requestQueue.add(jsonObjReq);
    }

    /**
     * Refreshes the album ListView when an item in the list changes,
     * an item is added, or an item is deleted
     */
    private void updateCreatorAlbums() {
        albumAdapter.clear();
        listCreatorAlbums();
    }

}