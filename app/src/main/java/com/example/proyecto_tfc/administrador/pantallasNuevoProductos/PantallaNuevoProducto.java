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

public class PantallaNuevoProducto extends AppCompatActivity {

    private FirebaseFirestore db;
    private EditText editNombre, editCategoria, editPrecio, editImagen;
    private Spinner spinnerColeccion;
    private String imagenSeleccionada;
    private ActivityResultLauncher<String> imagePickerLauncher;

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

        // Selector de imagen de la galería
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        editImagen.setText("Subiendo imagen...");

                        // Sube la imagen a Cloudinary usando el url de la imagen seleccionada de la galería
                        MediaManager.get().upload(uri)
                                .unsigned("shoppingsmart_preset")
                                .callback(new UploadCallback() {

                                    // Se ejecuta cuando la imagen se sube correctamente
                                    @Override
                                    public void onSuccess(String requestId, Map resultData) {
                                        // resultData contiene toda la info de la imagen subida
                                        // secure_url es la URL pública de Cloudinary con https
                                        imagenSeleccionada = resultData.get("secure_url").toString();
                                        editImagen.setText("Imagen subida ");
                                        Toast.makeText(PantallaNuevoProducto.this, "Imagen subida correctamente", Toast.LENGTH_SHORT).show();
                                    }

                                    // Se ejecuta si hay algún error al subir la imagen
                                    @Override
                                    public void onError(String requestId, ErrorInfo error) {
                                        editImagen.setText("");
                                        Toast.makeText(PantallaNuevoProducto.this, "Error al subir imagen", Toast.LENGTH_SHORT).show();
                                    }

                                    // Se ejecuta cuando empieza la subida
                                    @Override public void onStart(String requestId) {}
                                    // Se ejecuta mientras se va subiendo
                                    @Override public void onProgress(String requestId, long bytes, long totalBytes) {}
                                    // Se ejecuta si la subida se atrasa por falta de conexión
                                    @Override public void onReschedule(String requestId, ErrorInfo error) {}
                                })
                                // dispatch() hace que se suba segundo plano sin bloquear la app
                                .dispatch();
                    }
                }
        );

        // Botón Google Images
        btnGoogle.setOnClickListener(v -> {
            String query = editNombre.getText().toString().trim();
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://www.google.com/search?tbm=isch&q=" + query));
            startActivity(intent);
        });

        // Botón seleccionar imagen
        btnImagen.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        // Botón guardar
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
                            Toast.makeText(this, "Producto añadido correctamente", Toast.LENGTH_SHORT).show();
                            editNombre.setText("");
                            editCategoria.setText("");
                            editPrecio.setText("");
                            editImagen.setText("");

                            spinnerColeccion.setSelection(0);

                            imagenSeleccionada = null;

                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
                    );
        });

        // Botón cancelar
        btnCancelar.setOnClickListener(v -> finish());
    }
}