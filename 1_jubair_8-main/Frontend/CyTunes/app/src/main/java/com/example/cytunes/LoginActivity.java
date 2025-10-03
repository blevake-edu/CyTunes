package com.example.cytunes;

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
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Activity that lets the user login
 * @author Allison Arnold
 */
public class LoginActivity extends AppCompatActivity {

    /**
     * URL to access the server
     */
    private final static String URL = "http://coms-3090-011.class.las.iastate.edu:8080";

    /**
     * Button to send the login request
     */
    private Button loginButtonReq;

    /**
     * Text field to enter user password
     */
    private EditText passwordForm;

    /**
     * Text field to enter user username
     */
    private EditText loginForm;

    /**
     * Button that navigates to EditPassword Activity
     */
    private Button forgotPassword;

    /**
     * Button that navigates to Signup Activity
     */
    private Button goToSignUpPage;

    /**
     * Required onCreate method. Assigns views, onClick listeners to navigate to
     * EditPassword and Signup, sends data to GET request method to login user.
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        /* Assigning */
        loginButtonReq = findViewById(R.id.loginConfirmButton);
        passwordForm = findViewById(R.id.enterPasswordBlock);
        loginForm = findViewById(R.id.enterLoginBlock);
        forgotPassword = findViewById(R.id.forgotPasswordButton);
        goToSignUpPage = findViewById(R.id.signInButton);

        /* Go to Sign Up Page from Login Page */
        goToSignUpPage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });

        /* Click Login to send GET Request */
        loginButtonReq.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = loginForm.getText().toString();
                String password = passwordForm.getText().toString();
                //email and password are parameters to make get request
                makeJSONReqLoginGET(URL + "/users/email/" + email);
            }
        });

        /* Go to Edit Password */
        forgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LoginActivity.this, EditPasswordActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * GET request to login. Toast to indicate a successful or failed login.
     * Navigates to Home if successful.
     * @param url the server URL plus the user's email
     */
    private void makeJSONReqLoginGET(String url) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try{
                            String firstname = response.getJSONObject("user").getString("firstname");

                            CharSequence text = "Login successful" + firstname;
                            int duration = Toast.LENGTH_SHORT;
                            Toast toast = Toast.makeText(LoginActivity.this, text, duration);
                            toast.show();

                            JSONObject currentUser = response.getJSONObject("user");
                            User.login(currentUser.getString("id"), currentUser.getString("username"));

                            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                            startActivity(intent);
                        }catch(JSONException e){
                            e.printStackTrace();
                            CharSequence text = "Login failed";
                            int duration = Toast.LENGTH_SHORT;
                            Toast toast = Toast.makeText(LoginActivity.this, text, duration);
                            toast.show();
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