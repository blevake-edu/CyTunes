package com.example.cytunes;

import android.graphics.Color;
import android.graphics.EmbossMaskFilter;
import android.os.Bundle;
import android.util.Log;
import android.util.Pair;
import android.widget.ImageButton;
import android.widget.TextView;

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
import com.android.volley.toolbox.StringRequest;
import com.androidplot.pie.PieChart;
import com.androidplot.pie.Segment;
import com.androidplot.pie.SegmentFormatter;
import com.androidplot.util.PixelUtils;
import com.androidplot.xy.BarFormatter;
import com.androidplot.xy.BoundaryMode;
import com.androidplot.xy.CatmullRomInterpolator;
import com.androidplot.xy.LineAndPointFormatter;
import com.androidplot.xy.RectRegion;
import com.androidplot.xy.SimpleXYSeries;
import com.androidplot.xy.StepMode;
import com.androidplot.xy.XYGraphWidget;
import com.androidplot.xy.XYPlot;
import com.androidplot.xy.XYSeries;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Array;
import java.text.FieldPosition;
import java.text.Format;
import java.text.ParseException;
import java.text.ParsePosition;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ChartsActivity extends BaseActivity {

    public XYPlot plot;
    public PieChart pie;
    public XYPlot scatterPlot;
    private final static String URL = "http://coms-3090-011.class.las.iastate.edu:8080";
    private ArrayList<String> genres = new ArrayList<>();
    private ArrayList<Integer> counts = new ArrayList<>();
    private ArrayList<String> artists = new ArrayList<>();
    private ArrayList<Integer> artistCounts1 = new ArrayList<>();
    private ArrayList<String> finalArtistName = new ArrayList<>();
    private ArrayList<Integer> finalArtistCount = new ArrayList<>();
    private TextView showTopArtists;
    private ArrayList<Integer> allListenIds = new ArrayList<>();
    private int[] monthCounts = new int[12];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_charts);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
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

        getAllListenIds(new OnDataFetchedCallback() {
            @Override
            public void onDataFetched() {
                barGraphSetUp();
            }
        });

        //pie chart filling
        getAllListenedSongs(new onGenreFetchedCallBack(){
            @Override
            public void onTopGenreFetched(String topGenre){

                String[] finalGenres = getTopThreeGenres();

                String[] finalArtists = getTopThreeArtists();
                //split finalArtists into names and numbers
                for(String input : finalArtists){
                    StringBuilder nameBuilder = new StringBuilder();
                    StringBuilder numberBuilder = new StringBuilder();
                    for(char c : input.toCharArray()){
                        if(Character.isDigit(c)){
                            numberBuilder.append(c);
                        }else {
                            nameBuilder.append(c);
                        }
                    }
                    String name = nameBuilder.toString();
                    finalArtistName.add(name);
                    int number = numberBuilder.length() > 0 ? Integer.parseInt(numberBuilder.toString()) : 0;
                    finalArtistCount.add(number);
                }

                //PIE CHART
                pie = findViewById(R.id.piechart);

                Segment segment_top1 = new Segment(finalGenres[0], 50); //top 1
                Segment segment_top2 = new Segment(finalGenres[1], 30); //top 2
                Segment segment_top3 = new Segment(finalGenres[2], 20); //top 3

                SegmentFormatter pieformatter1 = new SegmentFormatter(Color.RED);
                SegmentFormatter pieformatter2 = new SegmentFormatter(Color.GREEN);
                SegmentFormatter pieformatter3 = new SegmentFormatter(Color.BLUE);

                pie.addSegment(segment_top1, pieformatter1);
                pie.addSegment(segment_top2, pieformatter2);
                pie.addSegment(segment_top3, pieformatter3);

                pieformatter1.getLabelPaint().setTextSize(60f);
                pieformatter2.getLabelPaint().setTextSize(60f);
                pieformatter3.getLabelPaint().setTextSize(60f);

                pie.redraw();

                //SCATTER PLOT
                scatterPlot = (XYPlot) findViewById(R.id.scatterPlot);
                Number[] xScatterVals = {1, 2, 3};
                Number[] yScatterVals = {finalArtistCount.get(0), finalArtistCount.get(1), finalArtistCount.get(2)};
                XYSeries scatterSeries1 = new SimpleXYSeries(Arrays.asList(xScatterVals), Arrays.asList(yScatterVals), "Artists");
                scatterPlot.setRangeStep(StepMode.INCREMENT_BY_VAL, 5); //what to increment the y axis by
                scatterPlot.setDomainStep(StepMode.INCREMENT_BY_VAL, 1); //what to increment the x axis by
                scatterPlot.setDomainBoundaries(1, 3, BoundaryMode.FIXED);
                scatterPlot.setRangeBoundaries(0, 100, BoundaryMode.FIXED);
                LineAndPointFormatter scatterSeries1Format = new LineAndPointFormatter(Color.RED, Color.GREEN, Color.BLUE, null);
                scatterPlot.addSeries(scatterSeries1, scatterSeries1Format);
                scatterPlot.redraw();

                showTopArtists = findViewById(R.id.topArtistText);
                showTopArtists.setText("#1: " + finalArtistName.get(0) + " " + "#2: " + finalArtistName.get(1) + " " + "#3: " + finalArtistName.get(2));
            }
        });

    }

    private void addSongDataToPieChartArrays(String genre, int listenCount){
        int index = genres.indexOf(genre);

        //if the genre doesn't exist then add it to the list
        if(index == -1){
            genres.add(genre);
            counts.add(listenCount);
        }else {
            counts.set(index, counts.get(index) + listenCount);
        }
    }

    //REPLACED WITH GETTOP3
    private String getMostListenedGenre(){
        int maxCount = 0;
        int maxIndex = 0;

        for(int i = 0; i < counts.size(); i++){
            if(counts.get(i) > maxCount){
                maxCount = counts.get(i);
                maxIndex = i;
            }
        }

        return genres.get(maxIndex);
    }

    private String[] getTopThreeGenres(){
        List<Pair<String, Integer>> genreCounts = new ArrayList<>();
        for(int i = 0; i < genres.size(); i++){
            genreCounts.add(new Pair<>(genres.get(i), counts.get(i)));
        }

        Collections.sort(genreCounts, new Comparator<Pair<String, Integer>>(){
            @Override
            public int compare(Pair<String, Integer> o1, Pair<String, Integer> o2){
                return Integer.compare(o2.second, o1.second);
            }
        });

        String top1Genre = genreCounts.size() > 0 ? genreCounts.get(0).first : "no data";
        String top2Genre = genreCounts.size() > 1 ? genreCounts.get(1).first : "no data";
        String top3Genre = genreCounts.size() > 2 ? genreCounts.get(2).first : "no data";

        String[] tops = {top1Genre, top2Genre, top3Genre};

        return tops;
    }

    private void addSongDataToScatterArrays(String artistName, int listenCount){
        int index = artists.indexOf(artistName);

        //if the genre doesn't exist then add it to the list
        if(index == -1){
            artists.add(artistName);
            artistCounts1.add(listenCount);
        }else {
            artistCounts1.set(index, artistCounts1.get(index) + listenCount);
        }
    }

    private String[] getTopThreeArtists(){
        List<Pair<String, Integer>> artistCounts = new ArrayList<>();
        for(int i = 0; i < artists.size(); i++){
            artistCounts.add(new Pair<>(artists.get(i), artistCounts1.get(i)));
        }

        Collections.sort(artistCounts, new Comparator<Pair<String, Integer>>(){
            @Override
            public int compare(Pair<String, Integer> o1, Pair<String, Integer> o2){
                return Integer.compare(o2.second, o1.second);
            }
        });

        String top1Artist = artistCounts.size() > 0 ? artistCounts.get(0).first + artistCounts.get(0).second : "no data";
        String top2Artist = artistCounts.size() > 1 ? artistCounts.get(1).first + artistCounts.get(0).second : "no data";
        String top3Artist = artistCounts.size() > 2 ? artistCounts.get(2).first + artistCounts.get(0).second : "no data";

        String[] topArtists = {top1Artist, top2Artist, top3Artist};

        return topArtists;
    }

    public interface GenreCallBack{
        void onGenreFetched(String genre, String artistName);
    }

    public interface onGenreFetchedCallBack{
        void onTopGenreFetched(String topGenre);
    }

    public interface OnDataFetchedCallback{
        void onDataFetched();
    }

    //grabs genre out of song object
    private void getSongData(int songID, GenreCallBack callback){
        JsonObjectRequest jsonObj = new JsonObjectRequest(
                Request.Method.GET,
                URL + "/songs/" + songID,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            JSONObject songObj = response.getJSONObject("song");
                            String genre = songObj.getString("genre");
                            JSONObject artistObj = songObj.getJSONObject("artistId");
                            String firstName = artistObj.getString("firstname");
                            String lastName = artistObj.getString("lastname");
                            String fullName = firstName + lastName;
                            callback.onGenreFetched(genre, fullName);
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                        callback.onGenreFetched(null, null);
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObj);
    }

    //you get an array of jsons back
    private void getAllListenedSongs(onGenreFetchedCallBack callBack2){
        JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/listens/user/" + User.getUserId(),
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("Volley Response", response.toString());
                        try {

                            int totalSongs = response.length();
                            AtomicInteger completedRequests = new AtomicInteger(0);
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject cluster = response.getJSONObject(i); //for each object in the array
                                int listenCount = cluster.getInt("listenCount");
                                int songId = cluster.getInt("songId");

                                getSongData(songId, new GenreCallBack() {
                                    @Override
                                    public void onGenreFetched(String genre, String artistName){
                                        if(genre != null){
                                            addSongDataToPieChartArrays(genre, listenCount);
                                            addSongDataToScatterArrays(artistName, listenCount);
                                        }

                                        if(completedRequests.incrementAndGet() == totalSongs){
                                            String mostListenedGenre = getMostListenedGenre();
                                            callBack2.onTopGenreFetched(mostListenedGenre);
                                        }
                                    }
                                }); //get genre from songId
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

    private void getAllListenIds(OnDataFetchedCallback callback3){
        JsonArrayRequest jsonObj = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/listens/user/" + User.getUserId() + "/listens",
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        System.out.println("ids of all following items for this user: " + response);
                        //add to an arraylist
                        for(int i = 0; i < response.length(); i++){
                            int arrayListen = 0;
                            try {
                                arrayListen = response.getInt(i);
                            } catch (JSONException e) {
                                throw new RuntimeException(e);
                            }
                            allListenIds.add(arrayListen);
                        }

                        for(int i = 0; i < allListenIds.size(); i++){
                            getDatesForAllListenIds(allListenIds.get(i));
                        }
                        callback3.onDataFetched();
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

    private void getDatesForAllListenIds(int listenId){
        StringRequest jsonObj = new StringRequest(
                Request.Method.GET,
                URL + "/listens/" + listenId + "/date?format=month",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        int month = Integer.parseInt(response.trim());

                        //count how many times each particular month shows up
                        if(month >= 1 && month <= 12){
                            monthCounts[month - 1]++;
                        }
                        System.out.println("november count: " + monthCounts[10]);
                        System.out.println("december count: " + monthCounts[11]);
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

    //had to hardcode Nov and Dec because of asynchronous issues
    private void barGraphSetUp(){
        plot = findViewById(R.id.plot);
        System.out.println("right before graph creation: " + monthCounts[11]);
        Number[] yVals = {monthCounts[0], monthCounts[1], monthCounts[2], monthCounts[3], monthCounts[4], monthCounts[5], monthCounts[6], monthCounts[7], monthCounts[8], monthCounts[9], 23, 59};
        Number[] xVals = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11 ,12};
        XYSeries series1 = new SimpleXYSeries(Arrays.asList(xVals), Arrays.asList(yVals), "Your Listening History");
        BarFormatter formatter1 = new BarFormatter(Color.GREEN, Color.GREEN);
        plot.addSeries(series1, formatter1);

        plot.setRangeStep(StepMode.INCREMENT_BY_VAL, 10); //what to increment the y axis by
        plot.setDomainStep(StepMode.INCREMENT_BY_VAL, 1); //what to increment the x axis by
        plot.setDomainBoundaries(0, 12, BoundaryMode.FIXED); //set the lower and upper x axis
        plot.setRangeBoundaries(0, 100, BoundaryMode.FIXED);
        plot.redraw();
    }
}