package com.example.cytunes;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Abstract class for code commonly shared across all application activities.
 *
 * @author Jordan Rios
 */
public abstract class BaseActivity extends AppCompatActivity {
    protected ImageButton homeNavButton, searchNavButton, libraryNavButton;
    protected CardView profileHeaderButton;
    protected User sessionUser;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        homeNavButton = findViewById(R.id.home_btn);
        searchNavButton = findViewById(R.id.search_btn);
        libraryNavButton = findViewById(R.id.userLibrary_btn);

        

    }

//    protected void setNavButtons() {
//        homeNavButton.setOnClickListener(v -> navigateTo(HomeActivity.class));
//        searchNavButton.setOnClickListener(v -> navigateTo(SearchSongsActivity.class));
//        libraryNavButton.setOnClickListener(v -> navigateTo(UserLibraryActivity.class));
//    }

    /**
     * Basic navigation method to start new activities
     * @param destination
     * The activity in which to start
     */
    protected void navigateTo(Class<?> destination) {
        if (!this.getClass().equals(destination)) {
            Intent intent = new Intent(this, destination);
            startActivity(intent);
        }
    }

}
