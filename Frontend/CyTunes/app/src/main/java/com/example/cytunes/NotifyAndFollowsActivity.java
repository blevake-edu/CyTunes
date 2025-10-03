package com.example.cytunes;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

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

public class NotifyAndFollowsActivity extends BaseActivity {

    private ListView followerView, notificationView;
    private FollowingListAdapter followAdapter, notificationAdapter;
    private final static String URL = "http://coms-3090-011.class.las.iastate.edu:8080";
    private Button hideNotify;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notify_and_follows);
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

        followerView = findViewById(R.id.followingRecyclerView);
        notificationView = findViewById(R.id.notifyRecyclerView);
        hideNotify = findViewById(R.id.hideButton);

        // Initialize the adapter with an empty list (data will be added later)
        followAdapter = new FollowingListAdapter(this, new ArrayList<>());
        followerView.setAdapter(followAdapter);
        //add data
        listFollowers();

        notificationAdapter = new FollowingListAdapter(this, new ArrayList<>());
        notificationView.setAdapter(notificationAdapter);
        getNotifications();

        //UNUSED
        //Clicking on a follower item should delete/unfollow the follower
        followerView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                String artistNameToUnfollow = followAdapter.getItem(i).getArtistNameForFollow();
                ListItemObjectForFollow itemtoRemove = followAdapter.getItem(i);
                unfollow(artistNameToUnfollow, itemtoRemove);
            }
        });

        hideNotify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(notificationView.getVisibility() == View.VISIBLE) {
                    notificationView.setVisibility(View.INVISIBLE);
                } else if(notificationView.getVisibility() == View.INVISIBLE){
                    notificationView.setVisibility(View.VISIBLE);
                }
            }
        });

    }

    //GET all followers for a user then add to the follower adapter to display
    private void listFollowers(){
        JsonArrayRequest jsonArr = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/following/" + User.getUserId(),
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        for(int i = 0; i < response.length(); i++){
                            try {
                                JSONObject jsonObject = response.getJSONObject(i);
                                String artistfollowerName = jsonObject.getString("firstname");
                                String artistfollowerNameLast = jsonObject.getString("lastname");
                                String artistFullName = artistfollowerName + " " + artistfollowerNameLast;

                                // Create a ListItemObject and add it to the adapter
                                ListItemObjectForFollow item = new ListItemObjectForFollow(artistFullName);
                                followAdapter.add(item);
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


    //UNUSED
    private void unfollow(String unfollowArtist, ListItemObjectForFollow toRemove){
        //remove from the adapter
        followAdapter.remove(toRemove);
        //remove visually
        followerView.setAdapter(followAdapter);
        //send a DELETE request to remove from table also
    }

    //first returns an array with objects. Per object is an id, user object, notification object
    private void getNotifications(){
        JsonArrayRequest jsonObj = new JsonArrayRequest(
                Request.Method.GET,
                URL + "/notifications/user/" + User.getUserId(),
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        for(int i = 0; i < response.length(); i++){
                            try {
                                //get the first object
                                JSONObject jsonObject = response.getJSONObject(i);
                                //get notification object in it
                                JSONObject notObj = jsonObject.getJSONObject("notification");
                                String message = notObj.getString("message");
                                String createdTime = notObj.getString("createdAt");
                                String fullNote = message + " " + createdTime;

                                ListItemObjectForFollow item = new ListItemObjectForFollow(fullNote);
                                notificationAdapter.add(item);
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
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObj);
    }
}