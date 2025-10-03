package com.example.visualstesting;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

public class HomeActivity extends AppCompatActivity {

    private TextView success;
    private TextView artistNews;
    private Button testPostAddButton;
    private Button deleteTestButton;
    //private final static String URL_JSON_REQ = "https://4ef110b3-5752-406c-a393-9eb843316fd9.mock.pstmn.io/Object/";
    private final static String URL_JSON_DELETREQ = "https://4ef110b3-5752-406c-a393-9eb843316fd9.mock.pstmn.io/delete_test";
    private final static String URL_JSON_REQ = "http://coms-3090-011.class.las.iastate.edu:8080/users/1"; //displays all user 1 info
    private final static String URL_JSON_POSTTEST = "http://coms-3090-011.class.las.iastate.edu:8080/songs";
    private final static String PLAIN_URL = "http://coms-3090-011.class.las.iastate.edu:8080";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String userID = getIntent().getStringExtra("id");
        String username = getIntent().getStringExtra("name");
        success = findViewById(R.id.successTester);
        success.setText(username);

        artistNews = findViewById(R.id.artistNews);
        //GET implementation
        makeJSONObjReq();

        testPostAddButton = findViewById(R.id.deleteTestButton);
        deleteTestButton = findViewById(R.id.actualDeleteTestbutton);

        deleteTestButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view){
                String testSongId = "12";
                makeJSONObjReqDelete(PLAIN_URL + "/songs/" + testSongId);
            }
        });

        //for artist id and album id -> they are hardcoded to 1 for user 1 but that'll need to be adjusted later
        testPostAddButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //makeJSONObjReqDelete(PLAIN_URL + "/songs/" + id);

                String title = "test title";
                JSONObject artistId = new JSONObject();
                try {
                    artistId.put("id", 1);
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                String genre = "test genre";
                JSONObject albumId = new JSONObject();
                try {
                    albumId.put("albumId", 1);
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                String filePath = "test/path";
                JSONObject postData = new JSONObject();
                try{
                    postData.put("title", title);
                    postData.put("artistId", artistId);
                    postData.put("genre", genre);
                    postData.put("albumId", albumId);
                    postData.put("LocalDateTime", null);
                    postData.put("filePath", filePath);
                }catch(Exception e){
                    e.printStackTrace();
                }
                POSTForAddSong(postData);
            }
        });
    }

    private void makeJSONObjReq() {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL_JSON_REQ,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        //artistNews.setText(response.toString());
                        try{
                        JSONObject student = response.getJSONObject("user");
                        String firstname = student.getString("firstname");
                        artistNews.setText("Hello " + firstname);
                        }catch(JSONException e){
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

    private void makeJSONObjReqDelete(String url){
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        //on success make a toast
                        CharSequence text = "Delete successful";
                        int duration = Toast.LENGTH_SHORT;
                        Toast toast = Toast.makeText(HomeActivity.this, text, duration);
                        toast.show();
                        artistNews.setText(response.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley error", error.toString());
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }

    //testing
    private void POSTForAddSong(JSONObject jsonRequest){
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.POST,
                URL_JSON_POSTTEST,
                jsonRequest,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        artistNews.setText(response.toString());
                        //this means it was successful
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