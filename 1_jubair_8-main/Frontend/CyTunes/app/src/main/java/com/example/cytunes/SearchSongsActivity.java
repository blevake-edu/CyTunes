package com.example.cytunes;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Activity that presents a search page to the user. They can filter
 * by multiple categories, type into a search bar, scroll and select a
 * song to be taken to the MusicPlayer.
 * @author Allison Arnold
 */
public class SearchSongsActivity extends BaseActivity {

    /**
     * Button that resets all the filter toggles and clears the scroll view.
     */
    private Button resetButton;

    /**
     * Toggles to filter by song title, artist name, genre, and album title.
     */
    private ToggleButton titleToggle, artistToggle, genreToggle, albumToggle;

    /**
     * Dropdown menus to filter by year and month.
     */
    private Spinner dateDropDown, dayDropDown;

    /**
     * Search bar the user can directly type in.
     */
    private SearchView searchBar;

    /**
     * View that holds the searchable list.
     */
    private ListView listView;

    /**
     * ArrayList that contains what is seen in the list view.
     */
    private ArrayList arrayList;

    /**
     * Adapter that manages the array list.
     */
    private ArrayAdapter adapter;

    /**
     * URL to connect to server, specifically for songs.
     */
    private final static String allsongsurl = "http://coms-3090-011.class.las.iastate.edu:8080/songs";

    /**
     * URL to connect to server.
     */
    private final static String URL = "http://coms-3090-011.class.las.iastate.edu:8080";

    /**
     * Required onCreate method. Contains assignments, setting the ArrayList, managing the
     * toggles and view.
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search_songs);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.search_songs), (v, insets) -> {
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
        searchBar = findViewById(R.id.searchSongsBar);
        listView = findViewById(R.id.listViewTester);
        albumToggle = findViewById(R.id.albumToggle);
        genreToggle = findViewById(R.id.genreToggle);
        titleToggle = findViewById(R.id.titleToggle);
        artistToggle = findViewById(R.id.artistToggle);
        dateDropDown = findViewById(R.id.dateDropdown);
        dayDropDown = findViewById(R.id.dayDropdown);
        resetButton = findViewById(R.id.resetButton);

        /* Create a list of items for the year spinner */
        String[] items = new String[]{"2000", "2005", "2010", "2015", "2020", "2024"};
        ArrayAdapter<String> dateAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, items);
        dateDropDown.setAdapter(dateAdapter);

        /* Selecting a year reorganizes the view by that year */
        dateDropDown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                int selectedItem = Integer.parseInt(items[i]);
                getSongsByDate(selectedItem);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        /* Create a list of items for the month spinner */
        String[] monthItems = new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"};
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, monthItems);
        dayDropDown.setAdapter(monthAdapter);

        /* Selecting a month reorganizes the view by that month */
        dayDropDown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                int selectedItem = Integer.parseInt(monthItems[i]);
                getSongsByMonth(selectedItem);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        /* Prepare the array list, adapter, and list view */
        arrayList = new ArrayList();
        adapter = new ArrayAdapter<>(getApplicationContext(), android.R.layout.simple_list_item_1, arrayList);
        listView.setAdapter(adapter);

        /* Completely resets the search page to fresh by
        *  clearing the arraylist, updating listview, setting
        * toggles to unchecked, and changing toggle colors back
        * to light gray. */
        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                titleToggle.setBackgroundColor(Color.LTGRAY);
                artistToggle.setBackgroundColor(Color.LTGRAY);
                genreToggle.setBackgroundColor(Color.LTGRAY);
                albumToggle.setBackgroundColor(Color.LTGRAY);
                titleToggle.setChecked(false);
                artistToggle.setChecked(false);
                genreToggle.setChecked(false);
                albumToggle.setChecked(false);
                arrayList.clear();
                listView.setAdapter(adapter);
            }
        });

        /* Clicking on an item in the list view does ... */
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                String selectedItem = (String) arrayList.get(i);
                //if the string contains...
                if(selectedItem.startsWith("GENRE: ")) {
                    getSongsByGenre(selectedItem);
                }
                if(selectedItem.startsWith("TITLE: ")){
                    sendSongToPlayer(selectedItem);
                }
                if(selectedItem.startsWith("ARTIST: ")){
                    goToArtistPage(selectedItem);
                }
                if(selectedItem.startsWith("ALBUM: ")){
                    goToAlbumPage(selectedItem);
                }
                Toast.makeText(SearchSongsActivity.this, selectedItem, Toast.LENGTH_LONG).show();
            }
        });


        /* Clicking on the song title toggle:
        * when checked: changes the color to red and calls for all songs
        * by title.
        * when not checked: changes the color to gray, clears the array list
        * and adapter */
        titleToggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if(titleToggle.isChecked()){
                    titleToggle.setBackgroundColor(Color.RED);
                    getAllSongsForSearch(1);
                }else if(!(titleToggle.isChecked())){
                    titleToggle.setBackgroundColor(Color.LTGRAY);
                    arrayList.clear();
                    listView.setAdapter(adapter);
                }
            }
        });

        /* Clicking on the artist name toggle:
         * when checked: changes the color to red and calls for all artists.
         * when not checked: changes the color to gray, clears the array list
         * and adapter */
        artistToggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if(artistToggle.isChecked()){
                    artistToggle.setBackgroundColor(Color.RED);
                    getAllSongsForSearch(2);
                }else if(!(artistToggle.isChecked())){
                    artistToggle.setBackgroundColor(Color.LTGRAY);
                    arrayList.clear();
                    listView.setAdapter(adapter);
                }
            }
        });

        /* Clicking on the genre toggle:
         * when checked: changes the color to red and calls for all genres.
         * when not checked: changes the color to gray, clears the array list
         * and adapter */
        genreToggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if(genreToggle.isChecked()){
                    genreToggle.setBackgroundColor(Color.RED);
                    getAllSongsForSearch(3);
                }else if(!(genreToggle.isChecked())){
                    genreToggle.setBackgroundColor(Color.LTGRAY);
                    arrayList.clear();
                    listView.setAdapter(adapter);
                }
            }
        });

        /* Clicking on the album toggle:
         * when checked: changes the color to red and calls for all albums
         * by title.
         * when not checked: changes the color to gray, clears the array list
         * and adapter */
        albumToggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if(albumToggle.isChecked()){
                    albumToggle.setBackgroundColor(Color.RED);
                    getAllAlbums();
                }else if(!(albumToggle.isChecked())){
                    albumToggle.setBackgroundColor(Color.LTGRAY);
                    arrayList.clear();
                    listView.setAdapter(adapter);
                }
            }
        });

        /* Manages the search bar so when a user starts to type, the view shows
        * only what matches their query. */
        searchBar.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if(arrayList.contains(query)){ //an arraylist containing all the data that can be searched
                    adapter.getFilter().filter(query);
                }else {
                    Toast.makeText(SearchSongsActivity.this, "No match found", Toast.LENGTH_LONG).show();
                }
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return false;
            }
        });
    }

    /**
     * GET request method that gets data to populate the list view
     * according the search type.
     * 1: song title
     * 2: artist name
     * 3: all genres
     * @param whichSearchType
     */
    private void getAllSongsForSearch(int whichSearchType){
        JsonArrayRequest jsonArr = new JsonArrayRequest(
                Request.Method.GET,
                allsongsurl,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("Volley Response", response.toString());

                        if(whichSearchType == 1) {
                            try {
                                for (int i = 0; i < response.length(); i++) {
                                    JSONObject songObj = response.getJSONObject(i);
                                    String aSong = songObj.getString("title");
                                    String songFinal = "TITLE: " + aSong;
                                    JSONObject artistObj = songObj.getJSONObject("artistId");
                                    String artistFirstName = artistObj.getString("firstname");
                                    String artistLastName = artistObj.getString("lastname");
                                    String artistFullName = " by " + artistFirstName + " " + artistLastName;
                                    String titleAndName = songFinal + artistFullName;
                                    if(!arrayList.contains(titleAndName)){
                                        arrayList.add(titleAndName);
                                    }
                                    listView.setAdapter(adapter);
                                }
                            } catch (JSONException e) {
                                throw new RuntimeException(e);
                            }
                        }else if(whichSearchType == 2){
                            try {
                                for (int i = 0; i < response.length(); i++) {
                                    JSONObject songObj = response.getJSONObject(i);
                                    JSONObject artistObj = songObj.getJSONObject("artistId");

                                    String artistID = artistObj.getString("id");

                                    String artistFirstName = artistObj.getString("firstname");
                                    String artistLastName = artistObj.getString("lastname");
                                    String artistFullName = "ARTIST: " + artistFirstName + " " + artistLastName + " " + artistID;
                                    if(!arrayList.contains(artistFullName)){
                                        arrayList.add(artistFullName);
                                    }
                                    listView.setAdapter(adapter);
                                }
                            } catch (JSONException e) {
                                throw new RuntimeException(e);
                            }
                        }else if(whichSearchType == 3){
                            try {
                                for (int i = 0; i < response.length(); i++) {
                                    JSONObject songObj = response.getJSONObject(i);
                                    String aGenre = songObj.getString("genre");
                                    String genreFinal = "GENRE: " + aGenre;
                                    if(!arrayList.contains(genreFinal)){
                                        arrayList.add(genreFinal);
                                    }
                                    listView.setAdapter(adapter);
                                }
                            } catch (JSONException e) {
                                throw new RuntimeException(e);
                            }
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

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArr);
    }

    /**
     * GET request to get album data to populate the list view.
     */
    private void getAllAlbums() {
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/albums",
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("Volley Response", response.toString());
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject albumObj = response.getJSONObject(i);
                                String albumTitle = albumObj.getString("title");
                                JSONObject albumArtist = albumObj.getJSONObject("creator");
                                String albumArtistFirst = albumArtist.getString("firstname");
                                String albumArtistLast = albumArtist.getString("lastname");
                                String albumArtistFull = albumArtistFirst + " " + albumArtistLast;
                                if(!arrayList.contains(albumTitle)){
                                    arrayList.add("ALBUM: " + albumTitle + " by " + albumArtistFull);
                                }
                                listView.setAdapter(adapter);
                            }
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

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrReq);
    }

    /**
     * GET request that gets all songs by the passed genre.
     * @param genre genre String extracted from the list view when it is clicked
     */
    private void getSongsByGenre(String genre) {
        //remove the "GENRE: "
        genre = genre.replaceAll("GENRE: ", "");
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/songs/search?genre=" + genre,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("Volley Response", response.toString());
                        try{
                            arrayList.clear();
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject songObj = response.getJSONObject(i);
                                String aSong = songObj.getString("title");
                                String songFinal = "TITLE: " + aSong;
                                JSONObject artistObj = songObj.getJSONObject("artistId");
                                String artistFirstName = artistObj.getString("firstname");
                                String artistLastName = artistObj.getString("lastname");
                                String artistFullName = " by " + artistFirstName + " " + artistLastName;
                                String titleAndName = songFinal + artistFullName;
                                if(!arrayList.contains(titleAndName)){
                                    arrayList.add(titleAndName);
                                }
                                listView.setAdapter(adapter);
                            }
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

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrReq);
    }

    /**
     * GET request that gets all songs by the passed year
     * @param year year selected through the drop down menu
     */
    private void getSongsByDate(int year) {
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/songs/search?year=" + year, //gets all the songs with that year
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("Volley Response", response.toString());
                        try{
                            arrayList.clear();
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject songObj = response.getJSONObject(i);
                                String aSong = songObj.getString("title");
                                String songFinal = "TITLE: " + aSong;
                                JSONObject artistObj = songObj.getJSONObject("artistId");
                                String artistFirstName = artistObj.getString("firstname");
                                String artistLastName = artistObj.getString("lastname");
                                String artistFullName = " by " + artistFirstName + " " + artistLastName;
                                String titleAndName = songFinal + artistFullName;
                                if(!arrayList.contains(titleAndName)){
                                    arrayList.add(titleAndName);
                                }
                                listView.setAdapter(adapter);
                            }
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

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrReq);
    }

    /**
     * GET request that gets all songs by the passed month
     * @param month month selected through the drop down menu
     */
    private void getSongsByMonth(int month) {
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/songs/search?month=" + month, //gets all the songs with that month
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("Volley Response", response.toString());
                        try{
                            arrayList.clear();
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject songObj = response.getJSONObject(i);
                                String aSong = songObj.getString("title");
                                String songFinal = "TITLE: " + aSong;
                                JSONObject artistObj = songObj.getJSONObject("artistId");
                                String artistFirstName = artistObj.getString("firstname");
                                String artistLastName = artistObj.getString("lastname");
                                String artistFullName = " by " + artistFirstName + " " + artistLastName;
                                String titleAndName = songFinal + artistFullName;
                                if(!arrayList.contains(titleAndName)){
                                    arrayList.add(titleAndName);
                                }
                                listView.setAdapter(adapter);
                            }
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

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrReq);
    }

    /**
     * If a song title is clicked on in the list view, this method
     * will navigate to the MusicPlayer and pass the song's ID to allow
     * it's data to be used.
     * @param song
     */
    private void sendSongToPlayer(String song){
        //add to listview on click thing: if string starts with TITLE, pass and call this
        song = song.replaceAll("TITLE: ", "");
        //also remove " by artist name"
        String[] tempSong = song.split(" by ");
        String songId = tempSong[0];

        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/songs/search?title=" + songId,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("Volley Response", response.toString());
                        try{
                            JSONObject songObj = response.getJSONObject(0);
                            String aSong = songObj.getString("songId");

                            Intent intent = new Intent(SearchSongsActivity.this, MusicPlayerActivity.class);
                            intent.putExtra("KEY_SONGID", aSong);
                            startActivity(intent);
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

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrReq);
    }

    /**
     * If an artist's name is clicked on in the list view, this method will
     * navigate to the artist's public profile page and pass the artist's data
     * to be used.
     * @param artist
     */
    private void goToArtistPage(String artist){
        String artistId = artist.replaceAll("[^0-9]", "");
        Log.d("ARTIST ID", artistId);

        Intent intent = new Intent(SearchSongsActivity.this, ArtistProfileActivity.class);
        intent.putExtra("KEY_ARTISTID", artistId);
        startActivity(intent);
    }

    /**
     * If an album title is clicked on in the list view, this method will
     * navigate to the album's page where all its songs are listed. The album's
     * data is also passed to the activity.
     * @param album
     */
    private void goToAlbumPage(String album){
        //isolate just the album title
        album = album.replaceAll("ALBUM: ", "");
        String albumTrimmed = album.split(" by ")[0];

        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/albums",
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("Volley Response", response.toString());
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject albumObj = response.getJSONObject(i);
                                String albumTitle = albumObj.getString("title"); //for each album get the title
                                if(albumTrimmed.equals(albumTitle)){ //if the titles match then grab the id and send it to the album activity
                                    int albumID = Integer.parseInt(albumObj.getString("albumId"));
                                    Intent intent = new Intent(SearchSongsActivity.this, AlbumActivity.class);
                                    intent.putExtra("KEY_ALBUMID", albumID);
                                    startActivity(intent);
                                }
                            }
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

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrReq);
    }
}