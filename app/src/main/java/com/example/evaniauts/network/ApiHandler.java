package com.example.evaniauts.network;

import android.content.Context;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

public class ApiHandler {
    private static RequestQueue queue;

    public static synchronized RequestQueue getInstance(Context context) {
        if (queue == null) {
            queue = Volley.newRequestQueue(context.getApplicationContext());
        }
        return queue;
    }
}
