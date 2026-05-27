package com.example.proyecto_tfc.menu_Arriba.recicleCarrito;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

// Android tiene dos tipos de animaciones:
// 1 - Animaciones de vista (las que usamos aqui):
//     - ScaleAnimation    → cambia el tamaño de una vista
//     - AlphaAnimation    → cambia la opacidad (invisible a visible o al reves)
//     - TranslateAnimation → mueve una vista de un sitio a otro
//     - RotateAnimation   → gira una vista
// 2 - Animaciones de propiedades (mas avanzadas, no las usamos aqui):
//     - ObjectAnimator, ValueAnimator
// Todas vienen incluidas en Android, no hace falta ninguna libreria externa
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.menu_Abajo.PantallaHistorialCompras;

/**
 * Pantalla splash que simula el proceso de pago.
 * Fase 1 - muestra el carrito animado durante 2.5 segundos.
 * Fase 2 - muestra el check verde durante 1.5 segundos.
 * Después salta al historial de compras.
 *
 * En esta pantalla se usa de manera principal el
 * paquete android.view.animation incluido en Android,
 *  * por lo que no requiere ninguna librería externa para hacer
 *  todo el splash de pago
 */
public class Splash_Pago extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash_pago);

        // Recoge las dos fases del XML y el icono del carrito
        LinearLayout faseProcesando = findViewById(R.id.faseProcesando);
        LinearLayout faseCompletado = findViewById(R.id.faseCompletado);
        ImageView iconoCarrito = findViewById(R.id.iconoCarrito);

        /**cScaleAnimation sirve para cambiar el tamaño de una vista.
         * En este caso hace que el icono del carrito
         * se agrande y se encoja continuamente
         * para crear un efecto de "pulso"  **/

        ScaleAnimation pulso = new ScaleAnimation(
                1f, 1.1f,
                1f, 1.1f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );

            //Esta linea indica que tarda 600 milisegundos en agrandarse
            pulso.setDuration(600);

             // Cuando termina de crecer,
            // vuelve al tamaño original
            pulso.setRepeatMode(Animation.REVERSE);

            // Y esta liena hace que la animación se repita infinitamente
            pulso.setRepeatCount(Animation.INFINITE);

            // Esta linea hace que empieze la animacion en el carrito
            iconoCarrito.startAnimation(pulso);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            // Para la animacion del carrito
            iconoCarrito.clearAnimation();
            faseProcesando.setVisibility(View.GONE);

            // Muestra la segunda fase de completada
            faseCompletado.setVisibility(View.VISIBLE);

            // AlphaAnimation: animacion de vista que cambia la OPACIDAD de una vista
            // Va de 0f (completamente invisible) a 1f (completamente visible)
            AlphaAnimation aparecer = new AlphaAnimation(0f, 1f);
            aparecer.setDuration(500);
            faseCompletado.startAnimation(aparecer);

            // Segundo Handler dentro del primero: espera 1.5 segundos mas
            // y cierra la pantalla para saltar al historial
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                 Intent intent = new Intent(Splash_Pago.this, PantallaHistorialCompras.class);
                intent.putExtra("desde", "pago");
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                 startActivity(intent);
                finish();
            }, 1500);

        }, 2500);
    }
}