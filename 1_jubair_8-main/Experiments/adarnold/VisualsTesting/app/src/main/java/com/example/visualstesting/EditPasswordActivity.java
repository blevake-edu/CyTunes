package com.example.visualstesting;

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

public class EditPasswordActivity extends AppCompatActivity {

    public final static String URL_JSON_REQ = "https://4ef110b3-5752-406c-a393-9eb843316fd9.mock.pstmn.io/put_test";
    //public final static String URL_JSON_REQ = "http://coms-3090-011.class.las.iastate.edu:8080/users/3"; //offical put
    public final static String URL = "http://coms-3090-011.class.las.iastate.edu:8080";
    private EditText currentPasswordBlock;
    private EditText newPasswordBlock;
    private EditText emailBlock;
    private Button confirmChangeButton;
    private TextView passwordSuccess;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_password);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        currentPasswordBlock = findViewById(R.id.currentPassword);
        newPasswordBlock = findViewById(R.id.newPassword);
        emailBlock = findViewById(R.id.verifyEmail);
        confirmChangeButton = findViewById(R.id.confirmPasswordChange);
        passwordSuccess = findViewById(R.id.passwordSuccess);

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

    private void changePassword(String currentPassword, String newPassword, String email){
        String url = URL + "/users/email/" + email;
        JSONObject params = new JSONObject();
        try{
            //params.put("current_password", currentPassword);
            params.put("password", newPassword);
            //params.put("email", email);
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
                        passwordSuccess.setText(response.toString());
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