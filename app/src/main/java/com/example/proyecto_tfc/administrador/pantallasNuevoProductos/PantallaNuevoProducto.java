package com.example.proyecto_tfc.administrador.pantallasNuevoProductos;

import android.net.Uri;
import android.os.Bundle;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.proyecto_tfc.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;


/**
 * Pantalla encargada de añadir nuevos productos a la base de datos.
 *
 * Esta clase permite al administrador:
 * - Introducir nombre, categoría y precio del producto.
 * - Seleccionar una colección mediante un Spinner.
 * - Buscar imágenes en Google Imágenes.
 * - Seleccionar una imagen desde la galería del dispositivo.
 * - Subir imágenes a Cloudinary usando su SDK para Android.
 * - Obtener automáticamente la URL pública de la imagen subida.
 * - Guardar el producto en Firebase Firestore.
 *
 * Funcionamiento general:
 * 1. El usuario selecciona una imagen desde la galería.
 * 2. El SDK de Cloudinary sube la imagen a la nube.
 * 3. Cloudinary devuelve una URL pública de la imagen.
 * 4. La URL se guarda junto al resto de datos del producto.
 * 5. Finalmente el producto se almacena en Firestore.
 *
 * También incluye validaciones básicas de campos
 * y navegación para volver atrás o cancelar el proceso.
 */

public class PantallaNuevoProducto extends AppCompatActivity {

    private FirebaseFirestore db;
    private EditText editNombre, editCategoria, editPrecio, editImagen;
    private Spinner spinnerColeccion;
    private String imagenSeleccionada;
    private ActivityResultLauncher<String> imagePickerLauncher;

    // Estados de control
    private boolean subidaEnCurso = false;
    private boolean imagenYaSubida = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_nuevo_producto);

        // Inicializa Cloudinary
        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", "dijpdt4fk");
        MediaManager.init(this, config);

        db = FirebaseFirestore.getInstance();

        editNombre = findViewById(R.id.editNombreProducto);
        editCategoria = findViewById(R.id.editCategoriaProducto);
        editPrecio = findViewById(R.id.editPrecioProducto);
        editImagen = findViewById(R.id.editImagenProducto);
        spinnerColeccion = findViewById(R.id.spinnerColeccion);

        Button btnGoogle = findViewById(R.id.btnGoogle);
        Button btnImagen = findViewById(R.id.btnSeleccionarImagen);
        Button btnGuardar = findViewById(R.id.btnGuardar);
        Button btnCancelar = findViewById(R.id.btnCancelar);

        // Spinner colecciones
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"Ropa", "Calzado", "Perfume"}
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerColeccion.setAdapter(adapter);

        // Selector de imagen
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {

                    if (uri != null) {

                        editImagen.setText("Subiendo imagen...");
                        subidaEnCurso = true;
                        imagenYaSubida = false;

                        /*
                         * SDK de Cloudinary:
                         * se encarga de toda la comunicación con la API
                         */
                        MediaManager.get().upload(uri)

                                .unsigned("shoppingsmart_preset")

                                .callback(new UploadCallback() {

                                    @Override
                                    public void onSuccess(String requestId, Map resultData) {

                                        imagenSeleccionada =
                                                resultData.get("secure_url").toString();

                                        editImagen.setText("Imagen subida correctamente");

                                        Toast.makeText(PantallaNuevoProducto.this,
                                                "Imagen subida correctamente",
                                                Toast.LENGTH_SHORT).show();

                                        subidaEnCurso = false;
                                        imagenYaSubida = true;
                                    }

                                    @Override
                                    public void onError(String requestId, ErrorInfo error) {

                                        editImagen.setText("");

                                        Toast.makeText(PantallaNuevoProducto.this,
                                                "Error al subir imagen",
                                                Toast.LENGTH_SHORT).show();

                                        subidaEnCurso = false;
                                        imagenYaSubida = false;
                                    }

                                    @Override public void onStart(String requestId) {}
                                    @Override public void onProgress(String requestId, long bytes, long totalBytes) {}
                                    @Override public void onReschedule(String requestId, ErrorInfo error) {}
                                })

                                .dispatch();
                    }
                }
        );

        // Botón Google Imágenes
        btnGoogle.setOnClickListener(v -> {

            String query = editNombre.getText().toString().trim();

            android.content.Intent intent =
                    new android.content.Intent(android.content.Intent.ACTION_VIEW);

            intent.setData(Uri.parse(
                    "https://www.google.com/search?tbm=isch&q=" + query
            ));

            startActivity(intent);
        });

        // Seleccionar imagen
        btnImagen.setOnClickListener(v ->
                imagePickerLauncher.launch("image/*")
        );

        // Guardar producto
        btnGuardar.setOnClickListener(v -> {

            String nombre = editNombre.getText().toString().trim();
            String categoria = editCategoria.getText().toString().trim();
            String precioStr = editPrecio.getText().toString().trim();
            String coleccion = spinnerColeccion.getSelectedItem().toString();

            if (nombre.isEmpty()) { editNombre.setError("El nombre es obligatorio"); return; }
            if (categoria.isEmpty()) { editCategoria.setError("La categoría es obligatoria"); return; }
            if (precioStr.isEmpty()) { editPrecio.setError("El precio es obligatorio"); return; }

            if (imagenSeleccionada == null || imagenSeleccionada.isEmpty()) {
                Toast.makeText(this, "Selecciona una imagen", Toast.LENGTH_SHORT).show();
                return;
            }

            double precio = Double.parseDouble(precioStr);

            Map<String, Object> producto = new HashMap<>();
            producto.put("nombre", nombre);
            producto.put("categoria", categoria);
            producto.put("precio", precio);
            producto.put("imagen", imagenSeleccionada);
            producto.put("collection", coleccion);

            db.collection(coleccion)
                    .add(producto)
                    .addOnSuccessListener(doc -> {

                        Toast.makeText(this,
                                "Producto añadido correctamente",
                                Toast.LENGTH_SHORT).show();

                        editNombre.setText("");
                        editCategoria.setText("");
                        editPrecio.setText("");
                        editImagen.setText("");

                        spinnerColeccion.setSelection(0);

                        imagenSeleccionada = null;
                        imagenYaSubida = false;

                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Error al guardar",
                                    Toast.LENGTH_SHORT).show()
                    );
        });

        // Botón volver atrás
        findViewById(R.id.btnVolver).setOnClickListener(v -> {

            if (subidaEnCurso) {
                Toast.makeText(this,
                        "Espera, la imagen se está subiendo",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            getOnBackPressedDispatcher().onBackPressed();
        });
        // Botón cancelar
        btnCancelar.setOnClickListener(v -> {

            if (subidaEnCurso) {
                Toast.makeText(this,
                        "Espera, la imagen se está subiendo",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            getOnBackPressedDispatcher().onBackPressed();
        });
    }
}