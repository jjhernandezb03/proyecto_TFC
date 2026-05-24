package com.example.proyecto_tfc.terminos;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import com.example.proyecto_tfc.R;


public class Fragmentos_Terminos extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragmento_licencia_terminos, container, false);


        ImageButton  botonVolver = view.findViewById(R.id.botonVolver);


        botonVolver.setOnClickListener(v -> {
            // Con esta linea vuelvo a la pantalla anterior sin crear un nuevo fragmento de inicio Sesion.
            getParentFragmentManager().popBackStack();
        });









        return view;
    }
}