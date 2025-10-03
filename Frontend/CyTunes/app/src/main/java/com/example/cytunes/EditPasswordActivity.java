package com.example.cytunes;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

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
 * Activity that lets the user change their password by typing their email
 * current password, and new password.
 * @author Allison Arnold
 */
public class EditPasswordActivity extends AppCompatActivity {

    /**
     * URL to access server
     */
    public final static String URL = "http://coms-3090-011.class.las.iastate.edu:8080";

    /**
     * Text field to enter current user password
     */
    private EditText currentPasswordBlock;

    /**
     * Text field to enter new user password
     */
    private EditText newPasswordBlock;

    /**
     * Text field to enter user's email address
     */
    private EditText emailBlock;

    /**
     * Button to initiate PUT request to change user's data
     */
    private Button confirmChangeButton;

    /**
     * Required onCreate method. Includes assignments for views and onClick listener
     * to send user's data to be updated.
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_password);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_edit_password), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        /* Assigning */
        currentPasswordBlock = findViewById(R.id.currentPassword);
        newPasswordBlock = findViewById(R.id.newPassword);
        emailBlock = findViewById(R.id.verifyEmail);
        confirmChangeButton = findViewById(R.id.confirmPasswordChange);

        /* Clicking "Confirm Change" sends the following fields to changePassword */
        confirmChangeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String currentPassword = currentPasswordBlock.getText().toString();
                String newPassword = newPasswordBlock.getText().toString();
                String email = emailBlock.getText().toString();
                //email and password are parameters to make post request
                changePassword(currentPassword, newPassword, email);
            }
        });
    }

    /**
     * PUT request. Takes user's data and updates their password.
     * @param currentPassword
     * @param newPassword
     * @param email
     */
    private void changePassword(String currentPassword, String newPassword, String email){
        String url = URL + "/users/email/" + email;
        JSONObject params = new JSONObject();
        try{
            //params.put("current_password", currentPassword);
            params.put("password", newPassword);
        }catch(JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest PUTrequest = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                params,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                    }
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(PUTrequest);
    }
}