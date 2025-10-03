package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

public class ProfilePictureActivity extends AppCompatActivity {
    private TextView changePictureText; //text describing page
    private CardView profileContainer;// users profile picture
    private Button back_home_btn; //sends user to main screen

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        //Set up UI elements
        changePictureText = findViewById(R.id.profile_msg_txt);
        profileContainer = findViewById(R.id.profilePicture);
        back_home_btn = findViewById(R.id.back_btn);

        Bundle extras = getIntent().getExtras();

        back_home_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //link this screen to main and send user back to main
                Intent goBack = new Intent(ProfilePictureActivity.this, MainActivity.class);
                goBack.putExtra("USERNAME", extras.getString("USERNAME"));  // key-value to pass to the MainActivity
                startActivity(goBack);
            }
        });

        profileContainer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                changePictureText.setText("Button clicked!");
            }
        });
    }
}
