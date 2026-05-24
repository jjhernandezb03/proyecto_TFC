package com.example.proyecto_tfc.Splash;


import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.proyecto_tfc.EleccionAcceso;
import com.example.proyecto_tfc.R;
import com.bumptech.glide.Glide;


/**
 * Activity que muestra una pantalla Splash (pantalla de carga) con un GIF animado
 * durante 4,5 segundos antes de ir a MainActivity.
 */
public class SplashActivity extends AppCompatActivity {

    private ImageView gif;

   // @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        gif = findViewById(R.id.intro_gif);

        // Cargar el GIF desde drawable usando Glide

        Glide.with(this)
                .asGif()
                .load(R.drawable.logo_splash)
                .into(gif);

        // Espera 3v segundos antes de abrir la pantalla principal
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, EleccionAcceso.class);
            startActivity(intent);
            finish();

        }, 3060);


    }
}

