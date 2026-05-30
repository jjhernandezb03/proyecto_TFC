package com.example.proyecto_tfc;

import android.app.Application;
import com.cloudinary.android.MediaManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Clase InicioCloudinary
 *
 * Esta clase extiende de Application y se encarga de la inicialización global
 * del servicio Cloudinary en la aplicación.
 *
 * Su objetivo principal es configurar Cloudinary una única vez al iniciar la app,
 * permitiendo que esté disponible en todas las Activities sin necesidad de
 * volver a inicializarlo en cada pantalla.
 *
 * Al ejecutarse el método onCreate() al inicio de la aplicación, se establece
 * la configuración de Cloudinary mediante el cloud_name, evitando así errores
 * de doble inicialización y mejorando la gestión global del servicio.
 *
 * Esta implementación garantiza un uso correcto y centralizado del servicio
 * de almacenamiento en la nube dentro de la aplicación.
 */


public class InicioCloudinary extends Application {

    @Override
    public void onCreate() {
        super.onCreate();


        // Con esto inicializa el servicio de cloudinary una sola vez al inicar la aplicacio
        // Esdto sirve para subir las fotos al cloudniary desde anadir porductos
        // de esta manera me aseguro a que cunado me salga de la pantalla añadir porductos
        // y me vuelva a entrar no se crasee la aplicacion.

        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", "dijpdt4fk");
        MediaManager.init(this, config);
    }
}