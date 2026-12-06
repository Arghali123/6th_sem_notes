package com.example.firstproject;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;

public class LifecycleExample extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_lifecycle);

        Toast.makeText(this, "On Create", Toast.LENGTH_LONG).show();
        Log.d("Life cycle method", "onCreate()");
    }

    @Override
    protected void onStart() {
        super.onStart();
        Toast.makeText(this, "On Start", Toast.LENGTH_LONG).show();
        Log.d("Life cycle method", "onStart()");

    }

    @Override
    protected void onResume() {
        super.onResume();
        Toast.makeText(this, "On Resume", Toast.LENGTH_LONG).show();
        Log.d("Life cycle method", "onResume()");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Toast.makeText(this, "On Pause", Toast.LENGTH_LONG).show();
        Log.d("Life cycle method", "onPause()");

    }

    @Override
    protected void onStop()
    {
        super.onStop();
        Toast.makeText(this, "On Stop", Toast.LENGTH_LONG).show();
        Log.d("Life cycle method", "onStop()");

    }

    protected void onDestroy()
    {
        super.onDestroy();
        Toast.makeText(this, "On Destroy", Toast.LENGTH_LONG).show();
        Log.d("Life cycle method", "onDestroy()");

    }
}
