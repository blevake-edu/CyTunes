package com.example.cytunes;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

//import okhttp3.MediaType;
//import okhttp3.MultipartBody;
//import okhttp3.OkHttpClient;
//import okhttp3.RequestBody;
//import okhttp3.ResponseBody;
//import retrofit2.Call;
//import retrofit2.Callback;
//import retrofit2.Retrofit;
//import retrofit2.converter.gson.GsonConverterFactory;



public class HomeActivity extends BaseActivity {

    /* Declarations */
    private CardView profileHeader;
    private CardView trendingSongsCard;
    private TextView success;
    private TextView artistNews;
    private Button chartButton;
    private ImageButton notificationBell;
    private final static String URL_JSON_REQ = "http://coms-3090-011.class.las.iastate.edu:8080/songs/1"; //used for testing with song 1
    private final static String URL_JSON_POSTTEST = "http://coms-3090-011.class.las.iastate.edu:8080/songs";
    private final static String PLAIN_URL = "http://coms-3090-011.class.las.iastate.edu:8080";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_home), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        profileHeader = findViewById(R.id.profile_header);

        profileHeader.setOnClickListener(v -> navigateTo(ProfileActivity.class));

        this.homeNavButton = findViewById(R.id.home_btn);
        this.searchNavButton = findViewById(R.id.search_btn);
        this.libraryNavButton = findViewById(R.id.userLibrary_btn);


        this.homeNavButton.setOnClickListener(v -> navigateTo(HomeActivity.class));
        this.searchNavButton.setOnClickListener(v -> navigateTo(SearchSongsActivity.class));
        this.libraryNavButton.setOnClickListener(v -> navigateTo(UserLibraryActivity.class));

        trendingSongsCard = findViewById(R.id.trending_songs_card);
        trendingSongsCard.setOnClickListener(v -> navigateTo(TrendingSongsPage.class));

        artistNews = findViewById(R.id.artistNews);
        success = findViewById(R.id.successTester);

        chartButton = findViewById(R.id.viewChartsButton);
        chartButton.setOnClickListener(v -> navigateTo(ChartsActivity.class));

        notificationBell = findViewById(R.id.notifyButton);
        notificationBell.setOnClickListener(v -> navigateTo(NotifyAndFollowsActivity.class));
    }


    /* GET Request Method: To show song title on home page */
    private void makeJSONObjReq() {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL_JSON_REQ, /* temporarily hardcoded */
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try{
                            artistNews.setText(response.toString());
                            JSONObject songObj = response.getJSONObject("song");
                            String songName = songObj.getString("title");
                            artistNews.setText("Song Tile:  " + songName);
                        }catch(Exception e){
                            e.printStackTrace();
                            artistNews.setText("error get failed");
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