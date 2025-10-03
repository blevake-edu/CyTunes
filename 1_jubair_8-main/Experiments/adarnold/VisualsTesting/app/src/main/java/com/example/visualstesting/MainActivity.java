package com.example.visualstesting;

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

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    //url goes here
    //private final static String URL_JSON_REQ = "http://coms-3090-011.class.las.iastate.edu:8080/users"; //official post
    private final static String URL_JSON_REQ = "https://4ef110b3-5752-406c-a393-9eb843316fd9.mock.pstmn.io/post_test";
    private final static String URL = "http://coms-3090-011.class.las.iastate.edu:8080";
    private final static String URL_LOGIN = "https://4ef110b3-5752-406c-a393-9eb843316fd9.mock.pstmn.io/user";
    private Button loginButtonReq;
    private TextView msgResponse;
    private EditText passwordForm;
    private EditText loginForm;
    private Button forgotPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //this was randomly populated for some reason
        //TextView viewById = findViewById(R.id.textView_name);
        //viewById.setText("Hello Allison");

        loginButtonReq = findViewById(R.id.loginConfirmButton);
        msgResponse = findViewById(R.id.jsonTester);
        passwordForm = findViewById(R.id.enterPasswordBlock);
        loginForm = findViewById(R.id.enterLoginBlock);
        forgotPassword = findViewById(R.id.forgotPasswordButton);

        loginButtonReq.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = loginForm.getText().toString();
                String password = passwordForm.getText().toString();
                //email and password are parameters to make post request
                makeJSONReqLoginGET(URL + "/users/email/" + email); //or username
                //makeJSONReqLoginGET(URL_LOGIN);
                //makeJSONObjReqPOST(email, password);
            }
        });

        forgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, EditPasswordActivity.class);
                startActivity(intent);
            }
        });
    }

    private void makeJSONObjReqPOST(String email, String password){
        JSONObject postParams = new JSONObject();
        try {
            postParams.put("email", email);
            postParams.put("password", password);
        } catch(JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.POST,
                URL_JSON_REQ,
                postParams,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        msgResponse.setText(response.toString());
                        moveToHomePage(response); //this means it was successful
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

    private void moveToHomePage(JSONObject response){
        try {
            String userID = response.getString("id");
            String username = response.getString("name");

            Intent intent = new Intent(MainActivity.this, HomeActivity.class);
            intent.putExtra("id", userID); //putExtra sends data across activities
            intent.putExtra("name", username);
            startActivity(intent);
        }catch (JSONException e){
            Log.e("JSON error", e.toString());
            e.printStackTrace();
        }
    }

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
                            msgResponse.setText(firstname);
                            CharSequence text = "Login successful" + firstname;
                            int duration = Toast.LENGTH_SHORT;
                            Toast toast = Toast.makeText(MainActivity.this, text, duration);
                            toast.show();

                            Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                            startActivity(intent);
                        }catch(JSONException e){
                            e.printStackTrace();
                            CharSequence text = "Login failed";
                            int duration = Toast.LENGTH_SHORT;
                            Toast toast = Toast.makeText(MainActivity.this, text, duration);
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