package com.example.cytunes;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

public class ProfileActivity extends BaseActivity {
    private RequestQueue requestQueue;

    private String URL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        requestQueue = Volley.newRequestQueue(this);

        URL = "http://coms-3090-011.class.las.iastate.edu:8080";

        this.homeNavButton = findViewById(R.id.home_btn);
        this.searchNavButton = findViewById(R.id.search_btn);
        this.libraryNavButton = findViewById(R.id.userLibrary_btn);


        this.homeNavButton.setOnClickListener(v -> navigateTo(HomeActivity.class));
        this.searchNavButton.setOnClickListener(v -> navigateTo(SearchSongsActivity.class));
        this.libraryNavButton.setOnClickListener(v -> navigateTo(UserLibraryActivity.class));

        CardView creatorDashTile =  findViewById(R.id.creator_dash_tile );

        creatorDashTile.setOnClickListener(v -> navigateTo(CreatorDashboardActivity.class));

        Button logoutButton = findViewById(R.id.log_out_btn);
        logoutButton.setOnClickListener(v -> logout());


    }

    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout Confirmation")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Code to execute when the user confirms deletion
                    User.logout();
                    Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();
                    navigateTo(LoginActivity.class);
                })
                .setNegativeButton("No", (dialog, which) -> {
                    // Code to execute when the user cancels
                    dialog.dismiss();
                })
                .show();
    }
    }

    /*
    //start of Volley Requests
    private void makeGETUserJsonObjReq(int user_id) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL + "/users/" + user_id,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try {
                            searchResponse.setText("User: " + response.getJSONObject("user").getString("username") + "\nID: " + response.getJSONObject("user").getString("id"));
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

        requestQueue.add(jsonObjReq);
    }

    private void makeDELETEUserJsonObjReq(int user_id) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.DELETE,
                URL + "/users/" + user_id,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try {
                            testResponseText.setText("Response: " + response.getString("message") + "\nStatus: " + response.getString("status"));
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

        requestQueue.add(jsonObjReq);
    }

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
                            createAlbumResponse.setText("Response: " + response.getString("message") +"\nStatus: "+ response.getString("status"));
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

    private void makeGETAlbumJsonObjReq(int album_id) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL + "/albums/" + album_id,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try {
                            findAlbumResponse.setText("Title: " + response.getJSONObject("album").getString("title") + "\nCreator: " + response.getJSONObject("album").getJSONObject("creator").getString("username"));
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

        requestQueue.add(jsonObjReq);
    }

    private void makeDELETEAlbumJsonObjReq(int album_id) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.DELETE,
                URL + "/albums/" + album_id,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try {
                            findAlbumResponse.setText("Response: " + response.getString("message") + "\nStatus: " + response.getString("status"));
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

        requestQueue.add(jsonObjReq);
    }

    private void makeUPDATEAlbumRequest(int album_id, JSONObject updatedAlbum) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.PUT,
                URL + "/albums/" + album_id,
                updatedAlbum,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley PUT Response", response.toString());
                        try {
                            updateAlbumResponse.setText("Response: " + response.getString("message") + "\nStatus: " + response.getString("status"));
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.d("Volley PUT Error", error.toString());
                    }
                });

        requestQueue.add(jsonObjReq);

    }
    */

