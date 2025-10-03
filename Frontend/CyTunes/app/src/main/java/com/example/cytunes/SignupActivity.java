package com.example.cytunes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Signup Activity to create a user account.
 *
 * @author Jordan Rios
 */
public class SignupActivity extends AppCompatActivity {

    private RequestQueue requestQueue;
    private EditText firstnameEditText;
    private EditText lastnameEditText;
    private EditText emailEditText;  // define username edittext variable
    private EditText usernameEditText;
    private EditText passwordEditText;  // define password edittext variable
    private EditText confirmEditText;   // define confirm edittext variable
    private Button loginButton;         // define login button variable
    private Button signupButton;        // define signup button variable
    private TextView testResponse;
    private String URL;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        requestQueue = Volley.newRequestQueue(this);

        //URL = "https://afec2dae-e157-4bfd-955d-dc27b4869bed.mock.pstmn.io";
        URL = "http://coms-3090-011.class.las.iastate.edu:8080";

        /* initialize UI elements */
        firstnameEditText = findViewById(R.id.signup_firstname_edt);
        lastnameEditText = findViewById(R.id.signup_lastname_edt);
        usernameEditText = findViewById(R.id.signup_username_edt);
        emailEditText = findViewById(R.id.signup_email_edt); // link to username edtext in the Signup activity XML
        passwordEditText = findViewById(R.id.signup_password_edt);  // link to password edtext in the Signup activity XML
        confirmEditText = findViewById(R.id.signup_confirm_edt);    // link to confirm edtext in the Signup activity XML
        loginButton = findViewById(R.id.signup_login_btn);    // link to login button in the Signup activity XML
        signupButton = findViewById(R.id.signup_signup_btn);  // link to signup button in the Signup activity XML
        testResponse = findViewById(R.id.signup_testResponse);

        /* click listener on login button pressed */
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when login button is pressed, use intent to switch to Profile Activity */
                Intent intent = new Intent(SignupActivity.this, HomeActivity.class);
                startActivity(intent);  // go to LoginActivity
            }
        });

        /* click listener on signup button pressed */
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* grab strings from user inputs */
                String firstname = firstnameEditText.getText().toString();
                String lastname = lastnameEditText.getText().toString();
                String username = usernameEditText.getText().toString();
                String email = emailEditText.getText().toString();
                String password = passwordEditText.getText().toString();
                String confirm = confirmEditText.getText().toString();

                if (password.equals(confirm)) {
                    Toast.makeText(getApplicationContext(), "Signing up", Toast.LENGTH_LONG).show();
                    JSONObject postData = new JSONObject();
                    try {
                        postData.put("firstname", firstname);
                        postData.put("lastname", lastname);
                        postData.put("username", username);
                        postData.put("email", email);
                        postData.put("password", password);
                        postData.put("userRole", "USER");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    makePostJsonObjReq(postData);
                } else {
                    Toast.makeText(getApplicationContext(), "Password don't match", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * POST request for creating a user
     * @param jsonRequest
     * The user object to upload
     */
    private void makePostJsonObjReq(JSONObject jsonRequest) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.POST,
                URL+"/users",
                jsonRequest,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try {
                            testResponse.setText("Response: " + response.getString("message") +"\nStatus: "+ response.getString("status"));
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
        Intent intent = new Intent(SignupActivity.this, ProfileActivity.class);
        startActivity(intent);
    }

}