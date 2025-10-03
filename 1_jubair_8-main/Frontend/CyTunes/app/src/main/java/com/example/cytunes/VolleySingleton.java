package com.example.cytunes;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

/**
 * Volley Singleton class provided by the Git Tutorial examples
 * to help simplify HTTP requests.
 * @author Allison Arnold
 */
public class VolleySingleton {

    /**
     * Single instance of VolleySingleton
     */
    private static VolleySingleton instance;

    /**
     * RequestQueue for network requests.
     */
    private RequestQueue requestQueue;

    /**
     * Application context
     */
    private static Context ctx;

    /**
     * Constructor to initialize the VolleySingleton with the applicaion context
     * @param context
     */
    private VolleySingleton(Context context){
        ctx = context;
        requestQueue = getRequestQueue();
    }

    /**
     * Retrieves the singleton instance, creates it if needed
     * @param context
     * @return the single instance
     */
    public static synchronized VolleySingleton getInstance(Context context){
        if(instance == null){
            instance = new VolleySingleton(context);
        }
        return instance;
    }

    /**
     * Retrieves the RequestQueue, initializing it if it doesn't already exist
     * @return a RequestQueue for handling network requests
     */
    public RequestQueue getRequestQueue(){
        if(requestQueue == null){
            requestQueue = Volley.newRequestQueue(ctx.getApplicationContext());
        }
        return requestQueue;
    }

    /**
     * Adds a network request to the RequestQueue
     * @param req the request to be added to the queue
     * @param <T> the type of the request
     */
    public <T> void addToRequestQueue(Request<T> req){getRequestQueue().add(req);}
}

